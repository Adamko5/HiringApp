# Toast and frontend error handling

The toast system is for transient action feedback and recoverable async failures.

Use a toast for:
- successful saves, uploads, and lifecycle actions
- mutation failures where the user can keep using the current page
- background or secondary-query failures
- unexpected global browser errors when the page can continue

Do not use a toast for:
- field validation such as missing title, invalid salary, or invalid country code
- sign-in credential errors that belong next to the form
- page-load failures where the main page cannot render useful content
- confirmation decisions such as close, archive, delete, or discard changes

Use `toast.success`, `toast.info`, `toast.warning`, and `toast.fromError` from `toast.ts`.
For common mutation flows, use `runWithToast` from `action.ts`.

Always provide a stable `dedupeKey` for repeated failures from the same action. This keeps retry loops and double-clicks from spamming the user.

API and service failures should be normalized through `$api/problem` before display. Low-level API wrappers should throw data-rich errors and should not show UI directly.
