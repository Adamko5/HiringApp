package com.hiringapp.storage.exception

import java.util.UUID

class FileNotFoundException(
    fileId: UUID,
) : RuntimeException("File $fileId was not found.")
