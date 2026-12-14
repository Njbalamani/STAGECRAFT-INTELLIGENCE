# Media Engine

## Implemented
- Media asset upload/download/list/delete with tenant-scoped local storage (`storage/`), checksum, content type, category.
- API: `/api/media` (multipart upload).
- Frontend Media Library page.

## Notes
No external CDN/object-store adapter is wired by default; storage root is configurable.
