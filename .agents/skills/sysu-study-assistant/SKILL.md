---
name: sysu-study-assistant
description: Use when helping with Sun Yat-sen University academic tasks such as checking grades, schedules, courses, exams, notices, registration, or training plans, or when asked to log into SYSU JWXT.
---

# SYSU Study Assistant

## Overview

This skill is the entry point for authenticated Sun Yat-sen University
academic queries. It drives `python/login_manager.py` to establish a
session, verifies that the session actually works, and then queries
`https://jwxt.sysu.edu.cn/` endpoints documented in `api-probe/document.md`.

## Quick Start

Run commands from the repository root.

```powershell
python .\python\sysu_session.py status
```

- If it exits `0`, use the returned `cookie` value as the
  `LYSESSIONID` cookie for all JWXT requests.
- If it exits non-zero, run:

```powershell
python .\python\sysu_session.py login
```

When off campus, append `--webvpn`. If CAS requires a captcha, pass
`--captcha <code>`; do not attempt to bypass it.

## Request Pattern

Every query needs only two things: the `LYSESSIONID` cookie (the
helper's `cookie` value) and a `Referer` header. No `user` cookie,
extra cookies, or `User-Agent` override is required.

Use `curl.exe` for JWXT requests. `Invoke-RestMethod` is rejected with
HTTP 401 on this machine even with the correct cookie, so it is not a
reliable client here.

```powershell
$session = python .\python\sysu_session.py status | ConvertFrom-Json
curl.exe -sS -H "Cookie: LYSESSIONID=$($session.cookie);" `
  -H "Referer: https://jwxt.sysu.edu.cn/" `
  "https://jwxt.sysu.edu.cn/<endpoint>"
```

For POST requests, add `-X POST -H "Content-Type: application/json" -d '<json>'`.

## Session Rule

Do not trust `LoginResult.success`. It is set by the login wrapper and
does not prove the JWXT session is usable. A session is valid only when
`status` returns a non-empty cookie and a real JWXT endpoint returns
`code 200`. Treat HTTP 401 from `Invoke-RestMethod` as a client failure,
not proof that the session expired. If any API returns
`53000007`, re-login once with
`sysu_session.py login`, verify `status` again, and retry the query.
If it still fails, stop and tell the user the session is invalid rather
than guessing.

## Network Rule

- Direct JWXT (`jwxt.sysu.edu.cn`) is the default.
- Use `--webvpn` when direct access fails because of campus-network
  restrictions or DNS; the login command will authenticate via
  `jwxt-443.webvpn.sysu.edu.cn`.
- WebVPN targets use the same `LYSESSIONID` rule; the helper selects the
  matching cookie host.

## Endpoint Lookup

`api-probe/document.md` is the endpoint reference. It contains exact
methods, paths, parameters, request bodies, and response shapes for
grades, schedules, courses, exams, notices, registration, student
status, training plans, and academic warnings. Read the relevant
section before constructing a nontrivial request.

Common verified endpoints:

| Task | Endpoint |
| --- | --- |
| Current semester | `GET /jwxt/base-info/acadyearterm/showNewAcadlist` |
| Grades | `GET /jwxt/achievement-manage/score-check/list` |
| Credit progress | `GET /jwxt/achievement-manage/score-check/credit-situation` |
| Selected courses | `POST /jwxt/choose-course-front-server/selectedCourse/list` |
| Exams | `POST /jwxt/examination-manage/classroomResource/queryStuEaxmInfo` |
| Notices | `GET /jwxt/system-manage/info-delivery` |

Before doing any course add/drop or other write operation, confirm the
request with the user. Re-running login is safe, but the CLI has a
frequency limit.

