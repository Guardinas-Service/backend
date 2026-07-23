<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# s3

## Purpose
AWS S3 adapter for profile-image upload/delete.

## Key Files
| File | Description |
|------|-------------|
| `S3Service.java` | Interface: `uploadProfileImage(MultipartFile)`, `deleteImage(String imageUrl)`, `getDefaultProfileUrl()`. |
| `S3ServiceImpl.java` | `@Service` implementation using AWS SDK v2 `S3Client`. Uploads under a `profile/{UUID}-{originalFilename}` key with `public-read` ACL, returns the constructed `https://{bucket}.s3.{region}.amazonaws.com/{key}` URL. `deleteImage` no-ops if the URL matches the default profile URL, otherwise extracts the key from the URL and deletes it. Bucket/region/default-URL come from `AwsS3Properties`. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
- `deleteImage` parses the S3 key out of the URL string (`imageUrl.substring(imageUrl.indexOf(".com/") + 5)`) rather than storing the key separately — if the URL format changes, this parsing breaks silently.
- Always compare against `getDefaultProfileUrl()` before deleting, so the shared default avatar is never deleted out from under other users.
- Unlike other `infrastructure` adapters, `S3Service`/`S3ServiceImpl` don't implement a `domain/*/port` interface — this is a plain `@Service`, not a hexagonal port adapter.

### Testing Requirements
No dedicated tests; would need a fake/mock `S3Client` (e.g. via AWS SDK's test utilities) to test meaningfully.

### Common Patterns
`@Service @RequiredArgsConstructor class S3ServiceImpl implements S3Service`, AWS SDK v2 builder-style request construction.

## Dependencies

### Internal
Configured via `../../config/AwsS3Properties`. Used by `../../application/` (or user controller) for profile-image endpoints.

### External
AWS SDK v2 (`software.amazon.awssdk.services.s3`), Spring Web `MultipartFile`.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
