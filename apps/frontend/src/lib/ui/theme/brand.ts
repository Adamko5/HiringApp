export const brandTheme = {
	name: 'HiringApp Blue',
	mood: ['trustworthy', 'clear', 'modern'],
	palette: {
		primary: {
			name: 'Deep navy',
			value: '#0f2747',
			usage: 'Brand anchors, primary actions, strong navigation states.'
		},
		accent: {
			name: 'Sky blue',
			value: '#38bdf8',
			usage: 'Highlights, focus states, active details, and emphasis.'
		},
		canvas: {
			name: 'Soft blue-white',
			value: '#f6faff',
			usage: 'Main application background and roomy public sections.'
		},
		surface: {
			name: 'White',
			value: '#ffffff',
			usage: 'Cards, forms, elevated content, and overlays.'
		},
		border: {
			name: 'Cool blue-gray',
			value: '#d7e3f4',
			usage: 'Borders, dividers, subtle framing, and quiet structure.'
		},
		text: {
			name: 'Ink blue',
			value: '#102033',
			usage: 'Primary text on light surfaces.'
		},
		textMuted: {
			name: 'Slate blue-gray',
			value: '#5d728c',
			usage: 'Secondary text, supporting copy, and metadata.'
		}
	}
} as const;
