# Swap manual mappers with some library

## Decisions

1. I would like to use some kind of library for all Mapper files.
2. At work, i used Mappie. I dont care what is used here. I want it to modern and simple to use.

## Implemented

1. Added Mappie as the mapper compiler plugin for backend services that own structural mapping:
   - `candidate`
   - `employer`
   - `notification`
   - `storage`

2. Aligned the Kotlin/Mappie toolchain:
   - Kotlin: `2.3.21`
   - Mappie: `2.3.21-2.4.1`
   - Mappie is declared once in the version catalog and applied per service.
   - Kotlin release/download: https://github.com/JetBrains/kotlin/releases/tag/v2.3.21
   - Kotlin release process/version docs: https://kotlinlang.org/docs/releases.html
   - Mappie Gradle setup docs: https://mappie.tech/getting-started/gradle-configuration/

3. Replaced pure manual request/response/entity mapper boilerplate with `ObjectMappie` mappings:
   - Candidate skill responses.
   - Candidate profile HTTP request/response mapping.
   - Employer company request/response mapping.
   - Employer profile HTTP request/response mapping.
   - Employer job HTTP request/response mapping.
   - Notification HTTP response and preference response mapping.
   - Storage file persistence-to-service and service-to-response mapping.

4. Kept real domain policy in Kotlin instead of hiding it inside generated mapping:
   - Candidate discovery anonymization and completeness scoring.
   - Candidate/employer profile default-setting assembly.
   - Employer job access/action computation.
   - Workspace-state derivation.

5. Removed the broken generated-implementation Spring bean config approach and made Spring inject mapper components directly.

6. Fixed storage's missing AWS SDK compile dependency while validating the Mappie setup.

## Validation

1. `.\gradlew.bat compileKotlin`
2. `.\gradlew.bat test`
3. `.\gradlew.bat spotlessCheck` was run; the Mappie files are formatted, but the repo-wide check is currently blocked by pre-existing formatting violations in auth/email/shared and unrelated service files.

## Deferred

1. If the project later wants mapper generation in domain assemblers too, split those classes first so policy calculations and structural DTO conversion are separate types. That will keep Mappie focused on predictable object mapping instead of business rules.
