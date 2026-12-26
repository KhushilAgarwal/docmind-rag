# Deployment and Release Guide

## Release windows
Production releases happen on Tuesdays and Thursdays between 11:00 and 15:00 IST. No releases on Fridays,
weekends or the last two working days of the month, because finance closes the books then.

## Before a release
Every release needs a merged pull request with one approval, a passing CI pipeline, a UAT sign-off sheet
and a numbered rollback plan. Database migrations must be backward compatible.

## During and after a release
The release owner watches error rates and latency dashboards for 30 minutes after deployment. If the error
rate doubles or a P1 is raised, roll back first and investigate afterwards.

## Hotfixes
Hotfixes outside the release window need approval from the engineering manager and must still pass CI.
