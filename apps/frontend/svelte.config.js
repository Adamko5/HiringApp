import adapter from '@sveltejs/adapter-node';

/** @type {import('@sveltejs/kit').Config} */
const config = {
	kit: {
		adapter: adapter(),
		alias: {
			$api: 'src/lib/api',
			$config: 'src/lib/config',
			$ui: 'src/lib/ui',
			$i18n: 'src/lib/i18n',
			$messages: 'messages'
		}
	},
	vitePlugin: {
		dynamicCompileOptions: ({ filename }) =>
			filename.includes('node_modules') ? undefined : { runes: true }
	}
};

export default config;
