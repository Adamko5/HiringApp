# Edit profile for Candidate

## Current state

| Area                                                                                 | Status                  |
|--------------------------------------------------------------------------------------|-------------------------|
| Backend `GET/PUT /api/candidate/me` — full profile, skills, previous roles, settings | ✅ Done                  |
| Frontend read layout + overview cards                                                | ✅ Done                  |
| Frontend editor (basics, visibility, preferences)                                    | ✅ Done                  |
| Skills editing in the UI                                                             | ✅ Done                  |
| Work history editing in the UI                                                       | ✅ Done                  |
| Enhanced summary editor                                                              | ✅ Done                  |
| Live preview panel                                                                   | ✅ Done                  |
| Profile strength meter                                                               | ✅ Done                  |
| Small refactor                                                                       | ✅ Done                  |
| Rework all icons                                                                     | ✅ Done                  |
| Photo / CV upload                                                                    | Done                    |

**Phase A (backend):** No changes needed. `PUT /api/candidate/me` bulk-replace is sufficient.

## Implementation steps

1. **Skills autocomplete + tag management**
    - `skills/SkillEditor.svelte` — tag chips with remove button
    - `skills/SkillAutocomplete.svelte` — typeahead search against shared skills catalog, smart suggestions
    - `skills/SkillChip.svelte` — individual skill tag
    - `skills/skill-editor.ts` — state, API helpers
    - Drag-to-reorder chips. Empty state: "Add your first skill"

2. **Work history CRUD**
    - `work-history/WorkHistoryEditor.svelte` — card list + add/edit/delete
    - `work-history/WorkHistoryCard.svelte` — single role card with edit/delete/drag
    - `work-history/WorkHistoryForm.svelte` — inline form (title, company, dates, type, description, skills)
    - `work-history/work-history-editor.ts` — state, validation, API helpers
    - Empty state: "Add your previous roles"

3. **Enhanced summary editor**
    - `summary/SummaryEditor.svelte` — textarea with good typography, char count, placeholder
    - No Markdown toolbar (plain text for now)

4. **Live profile preview panel**
    - `preview/ProfilePreview.svelte` — desktop: side-by-side with editor, mobile: toggle
    - `preview/ProfilePreviewCard.svelte` — mini card showing employer view
    - Real-time update as user types

5. **Profile strength meter**
    - `strength/ProfileStrength.svelte` — progress bar + section checklist
    - `strength/strength.ts` — scoring logic (basics, skills, work history, summary)
    - Click incomplete section → scroll + focus

6. **Small refactor of: src/lib/ui/profile/candidate/**
    - The folder doesnt follow the strucutre of the ## New files
    - Generally, just a small refactor of the placement of the files is required.
        - Put similar files into subfolders like it is shown in ## New files

7. **Rework all icons**
    - Currently, the icons are literally hard coded svg snippets.
    - I would like to add some library with icons. Something free and simple to use. The only one i know from the top of my head are Bootstrap icons.
    - This decision needs to be made, added as a dependency and then ALL the existing icons need to be replaced by these.
    - Components that use icons like IconButton need to be reworked so they work well with this change. For example, the size of the icon should scale with the button size from component input...

8. **Storage infra + uploads (photo + CV)**
    1. **Storage decision + docs** ✅ Done
        - Default local provider: Garage
        - App contract: S3-compatible abstraction, not provider-specific code
        - Document provider options, env vars, and access model
    2. **Local storage infra** ✅ Done
        - Add Garage to Docker Compose for local/full-app workflows
        - Add local Garage config, persistent volumes, default bucket/key env vars
        - Keep host endpoint and internal Docker endpoint separate
    3. **Backend storage module** ✅ Done
        - New `storage` service: `POST /api/storage/upload`, `GET /api/storage/files/{id}`, `GET /api/storage/files/{id}/download`
        - `files` Flyway migration (`id`, `user_id`, `filename`, `content_type`, `size`, `storage_key`, `created_at`)
        - S3-compatible adapter behind storage service interfaces
        - Validate file type, file size, authenticated ownership
    4. **Gateway + security** ✅ Done
        - Route `/api/storage/**`
        - Stream downloads through backend first so ownership checks are enforced
    5. **Candidate profile file references** ✅ Done
        - Add `photo_file_id`, `cv_file_id` to `candidate_profile` (nullable)
        - Update `PUT /api/candidate/me` to accept optional `photoFileId`, `cvFileId`
        - Regenerate OpenAPI + frontend client
    6. **Frontend upload API** ✅ Done
        - Generated client integration
        - `uploads/upload.ts` — app-specific API helpers and error mapping
    7. **Frontend upload UI** ✅ Done
        - `uploads/PhotoUpload.svelte` — dropzone, preview, crop later if needed
        - `uploads/CvUpload.svelte` — file picker, metadata display
        - Wire uploads into candidate editor
    8. **Polish + lifecycle** ✅ Done
        - Replace-file behavior
        - Orphan file cleanup policy
        - MIME sniffing, extension policy, max-size copy
9. **Polish** Done
    - Animations, transitions, empty states, mobile responsiveness

## New files

```
src/lib/ui/profile/candidate/
├── CandidateProfilePage.svelte        (enhanced)
├── CandidateProfileEditor.svelte      (refactored)
├── CandidateProfilePreview.svelte     NEW
├── editor.ts                          (extended)
├── profile.ts                         (extended)
├── skills/
│   ├── SkillEditor.svelte             NEW
│   ├── SkillChip.svelte               NEW
│   ├── SkillAutocomplete.svelte       NEW
│   └── skill-editor.ts                NEW
├── work-history/
│   ├── WorkHistoryEditor.svelte       NEW
│   ├── WorkHistoryCard.svelte         NEW
│   ├── WorkHistoryForm.svelte         NEW
│   └── work-history-editor.ts         NEW
├── summary/
│   └── SummaryEditor.svelte           NEW
├── preview/
│   ├── ProfilePreview.svelte          NEW
│   └── ProfilePreviewCard.svelte      NEW
├── strength/
│   ├── ProfileStrength.svelte         NEW
│   └── strength.ts                    NEW
└── uploads/
    ├── PhotoUpload.svelte             NEW
    ├── CvUpload.svelte                NEW
    └── upload.ts                      NEW
```

## Design rules
- Inline editing (no separate edit pages, no modals)
- Real-time preview + strength meter updates
- Every empty state designed
- Mobile-first CSS
- Keyboard accessible (Enter to add, Backspace to remove)
