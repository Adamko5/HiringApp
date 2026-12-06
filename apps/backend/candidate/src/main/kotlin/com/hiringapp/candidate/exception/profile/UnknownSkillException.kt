package com.hiringapp.candidate.exception.profile

import java.util.UUID

class UnknownSkillException(
    missingSkillIds: Collection<UUID>,
) : RuntimeException(
        "Unknown skill ids: ${missingSkillIds.sorted().joinToString(", ")}",
    )
