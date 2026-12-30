/* SPDX-License-Identifier: GPL-2.0-only */
/* Copyright (C) 2026 CVE-2026-97935 research contributors */
/* CVE-2026-97935 runtime profile loader.
 * Flat key=value text: blank lines and lines starting with '#' are ignored,
 * values are trimmed at both ends, duplicate keys are rejected. */
#define _GNU_SOURCE
#include "profile97935.h"

#include <ctype.h>
#include <errno.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

static char *trim_inplace(char *s)
{
	char *end;

	while (*s && isspace((unsigned char)*s))
		s++;
	end = s + strlen(s);
	while (end > s && isspace((unsigned char)end[-1]))
		*--end = 0;
	return s;
}

int p979_profile_load(struct p979_profile *p, const char *path)
{
	FILE *f;
	char line[8192];
	unsigned int lineno = 0;

	if (!p || !path)
		return -1;
	memset(p, 0, sizeof(*p));
	f = fopen(path, "r");
	if (!f) {
		fprintf(stderr, "profile: cannot open %s: %s\n", path,
			strerror(errno));
		return -1;
	}
	while (fgets(line, sizeof(line), f)) {
		char *p0, *eq, *key, *value;
		size_t len = strlen(line);

		lineno++;
		if (len == sizeof(line) - 1 && line[len - 1] != '\n') {
			fprintf(stderr, "profile: %s:%u: line too long\n", path,
				lineno);
			fclose(f);
			p979_profile_free(p);
			return -1;
		}
		p0 = trim_inplace(line);
		if (!*p0 || *p0 == '#')
			continue;
		eq = strchr(p0, '=');
		if (!eq) {
			fprintf(stderr, "profile: %s:%u: missing '='\n", path,
				lineno);
			fclose(f);
			p979_profile_free(p);
			return -1;
		}
		*eq = 0;
		key = trim_inplace(p0);
		value = trim_inplace(eq + 1);
		if (!*key || !*value) {
			fprintf(stderr, "profile: %s:%u: empty key or value\n",
				path, lineno);
			fclose(f);
			p979_profile_free(p);
			return -1;
		}
		if (p979_profile_get(p, key)) {
			fprintf(stderr, "profile: %s:%u: duplicate key %s\n",
				path, lineno, key);
			fclose(f);
			p979_profile_free(p);
			return -1;
		}
		{
			struct p979_profile_entry *ne = realloc(
				p->entries,
				(p->count + 1) * sizeof(*p->entries));

			if (!ne) {
				fprintf(stderr, "profile: out of memory\n");
				fclose(f);
				p979_profile_free(p);
				return -1;
			}
			p->entries = ne;
			p->entries[p->count].key = strdup(key);
			p->entries[p->count].value = strdup(value);
			if (!p->entries[p->count].key ||
			    !p->entries[p->count].value) {
				fprintf(stderr, "profile: out of memory\n");
				fclose(f);
				p979_profile_free(p);
				return -1;
			}
			p->count++;
		}
	}
	if (ferror(f)) {
		fprintf(stderr, "profile: read error on %s\n", path);
		fclose(f);
		p979_profile_free(p);
		return -1;
	}
	fclose(f);
	return 0;
}

void p979_profile_free(struct p979_profile *p)
{
	size_t i;

	if (!p)
		return;
	for (i = 0; i < p->count; i++) {
		free(p->entries[i].key);
		free(p->entries[i].value);
	}
	free(p->entries);
	memset(p, 0, sizeof(*p));
}

const char *p979_profile_get(const struct p979_profile *p, const char *key)
{
	size_t i;

	if (!p || !key)
		return NULL;
	for (i = 0; i < p->count; i++)
		if (!strcmp(p->entries[i].key, key))
			return p->entries[i].value;
	return NULL;
}

int p979_profile_get_u64(const struct p979_profile *p, const char *key,
			 uint64_t *value)
{
	const char *text = p979_profile_get(p, key);
	char *end = NULL;
	unsigned long long v;

	if (!text || !value)
		return -1;
	errno = 0;
	v = strtoull(text, &end, 0);
	if (errno || end == text)
		return -1;
	while (end && isspace((unsigned char)*end))
		end++;
	if (end && *end)
		return -1;
	*value = (uint64_t)v;
	return 0;
}

int p979_profile_parse_hex_bytes(const char *text, unsigned char *out,
				 size_t cap, size_t *out_len)
{
	const char *p = text;
	size_t n = 0;

	if (!text || !out || !out_len)
		return -1;
	while (*p) {
		unsigned int v = 0;
		int digits = 0;

		while (*p && isspace((unsigned char)*p))
			p++;
		if (!*p)
			break;
		while (*p && !isspace((unsigned char)*p)) {
			unsigned int d;

			if (*p >= '0' && *p <= '9')
				d = (unsigned int)(*p - '0');
			else if (*p >= 'a' && *p <= 'f')
				d = (unsigned int)(*p - 'a' + 10);
			else if (*p >= 'A' && *p <= 'F')
				d = (unsigned int)(*p - 'A' + 10);
			else
				return -1;
			if (digits >= 2)
				return -1;
			v = (v << 4) | d;
			digits++;
			p++;
		}
		if (!digits || n >= cap)
			return -1;
		out[n++] = (unsigned char)v;
	}
	*out_len = n;
	return n ? 0 : -1;
}
