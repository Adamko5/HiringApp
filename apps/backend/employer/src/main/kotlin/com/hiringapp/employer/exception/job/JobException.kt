package com.hiringapp.employer.exception.job

class CompanyNotFoundException(
    message: String,
) : RuntimeException(message)

class CompanyAccessDeniedException(
    message: String,
) : RuntimeException(message)

class CompanyValidationException(
    message: String,
) : RuntimeException(message)

class JobNotFoundException(
    message: String,
) : RuntimeException(message)

class JobAccessDeniedException(
    message: String,
) : RuntimeException(message)

class InvalidJobTransitionException(
    message: String,
) : RuntimeException(message)

class JobValidationException(
    message: String,
) : RuntimeException(message)

class SkillNotFoundException(
    message: String,
) : RuntimeException(message)
