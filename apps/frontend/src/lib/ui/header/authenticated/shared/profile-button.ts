const firstVisibleCharacterPattern = /[A-Za-z0-9]/;

export const deriveProfileInitial = (email: string, fallback: string) => {
	const trimmedEmail = email.trim();
	const match = trimmedEmail.match(firstVisibleCharacterPattern);

	return match?.[0]?.toUpperCase() ?? fallback.toUpperCase();
};
