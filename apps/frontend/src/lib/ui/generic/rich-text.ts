const escapeHtml = (value: string) =>
	value.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');

export const renderRichTextareaHtml = (text: string): string =>
	text
		.split('\n')
		.map((line) => {
			if (!line.trim()) return '<div class="h-3"></div>';

			let processed = escapeHtml(line);

			processed = processed.replace(
				/\*\*(.+?)\*\*/g,
				'<strong class="font-semibold">$1</strong>'
			);
			processed = processed.replace(/(?<!\*)\*(?!\*)(.+?)(?<!\*)\*(?!\*)/g, '<em>$1</em>');

			if (processed.trim().startsWith('- ')) {
				return `<li class="ml-4 list-disc text-base leading-6 text-app-text">${processed.trim().slice(2)}</li>`;
			}

			if (/^\d+\.\s/.test(processed.trim())) {
				return `<li class="ml-4 list-decimal text-base leading-6 text-app-text">${processed.trim().replace(/^\d+\.\s/, '')}</li>`;
			}

			return `<p class="text-base leading-6 text-app-text">${processed}</p>`;
		})
		.join('');
