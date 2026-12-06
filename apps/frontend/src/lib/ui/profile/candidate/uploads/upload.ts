import {
	download,
	fileMetadata,
	upload,
	type FileResponse,
	type ProblemDetail
} from '$api/generated/storage';
import {
	downloadOptions as generatedDownloadOptions,
	fileMetadataOptions as generatedFileMetadataOptions,
	fileMetadataQueryKey as generatedFileMetadataQueryKey,
	uploadMutation as generatedUploadMutation
} from '$api/generated/storage/@tanstack/svelte-query.gen';
import { getFrontendErrorMessage } from '$api/problem';

export type UploadedFile = FileResponse;

export const candidateUploadLimits = {
	maxFileSizeBytes: 10 * 1024 * 1024,
	photoContentTypes: ['image/jpeg', 'image/png', 'image/webp'],
	photoExtensions: ['jpg', 'jpeg', 'png', 'webp'],
	cvContentTypes: ['application/pdf'],
	cvExtensions: ['pdf']
} as const;

export type CandidateUploadKind = 'photo' | 'cv';

export class CandidateUploadError extends Error {
	constructor(
		message: string,
		readonly problem?: ProblemDetail
	) {
		super(message);
		this.name = 'CandidateUploadError';
	}
}

const formatFileSize = (bytes: number) => {
	const megabytes = bytes / (1024 * 1024);

	return `${megabytes.toFixed(megabytes >= 10 ? 0 : 1)} MB`;
};

const allowedContentTypesFor = (kind: CandidateUploadKind): ReadonlyArray<string> =>
	kind === 'photo' ? candidateUploadLimits.photoContentTypes : candidateUploadLimits.cvContentTypes;

const allowedExtensionsFor = (kind: CandidateUploadKind): ReadonlyArray<string> =>
	kind === 'photo' ? candidateUploadLimits.photoExtensions : candidateUploadLimits.cvExtensions;

const getFileExtension = (filename: string) =>
	filename.includes('.') ? filename.split('.').at(-1)?.toLowerCase() : undefined;

export const validateCandidateUploadFile = (file: File, kind: CandidateUploadKind): string | null => {
	if (file.size > candidateUploadLimits.maxFileSizeBytes) {
		return `File must be ${formatFileSize(candidateUploadLimits.maxFileSizeBytes)} or smaller.`;
	}

	if (!allowedExtensionsFor(kind).includes(getFileExtension(file.name) ?? '')) {
		return kind === 'photo'
			? 'Photo filename must end in .jpg, .jpeg, .png, or .webp.'
			: 'CV filename must end in .pdf.';
	}

	if (!allowedContentTypesFor(kind).includes(file.type)) {
		return kind === 'photo'
			? 'Photo must be a JPEG, PNG, or WebP image.'
			: 'CV must be a PDF file.';
	}

	return null;
};

export const getCandidateUploadErrorMessage = (
	error: unknown,
	fallback = 'Unable to upload this file right now.'
) => getFrontendErrorMessage(error, fallback);

const logUploadFailure = (file: File, kind: CandidateUploadKind, error: unknown) => {
	console.error('Candidate file upload failed', {
		kind,
		filename: file.name,
		contentType: file.type,
		size: file.size,
		error
	});
};

export const uploadCandidateFile = async (
	file: File,
	kind: CandidateUploadKind
): Promise<UploadedFile> => {
	const validationError = validateCandidateUploadFile(file, kind);
	if (validationError) {
		throw new CandidateUploadError(validationError);
	}

	try {
		const { data } = await upload({
			body: { file },
			requestValidator: undefined,
			throwOnError: true
		});

		return data;
	} catch (error) {
		logUploadFailure(file, kind, error);
		throw new CandidateUploadError(getCandidateUploadErrorMessage(error), error as ProblemDetail);
	}
};

export const readCandidateFileMetadata = async (fileId: string): Promise<UploadedFile> => {
	const { data } = await fileMetadata({
		path: { id: fileId },
		throwOnError: true
	});

	return data;
};

export const downloadCandidateFile = async (fileId: string): Promise<Blob | File> => {
	const { data } = await download({
		path: { id: fileId },
		throwOnError: true
	});

	return data;
};

export const uploadCandidateFileMutation = generatedUploadMutation;
export const candidateFileMetadataOptions = generatedFileMetadataOptions;
export const candidateFileMetadataQueryKey = generatedFileMetadataQueryKey;
export const downloadCandidateFileOptions = generatedDownloadOptions;
