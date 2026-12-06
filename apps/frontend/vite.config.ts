import { defineConfig } from 'vitest/config';
import { loadEnv } from 'vite';
import tailwindcss from '@tailwindcss/vite';
import { sveltekit } from '@sveltejs/kit/vite';

export default defineConfig(({ mode }) => {
	const env = loadEnv(mode, process.cwd(), '');
	const proxyTarget = env.GATEWAY_DEV_PROXY_TARGET?.trim() || 'http://localhost:8080';

	return {
		plugins: [tailwindcss(), sveltekit()],
		server: proxyTarget
			? {
					proxy: {
						'/api': {
							target: proxyTarget,
							changeOrigin: true,
							secure: false
						}
					}
				}
			: undefined,
		test: {
			expect: { requireAssertions: true },
			passWithNoTests: true,
			projects: [
				{
					extends: './vite.config.ts',
					test: {
						name: 'server',
						environment: 'node',
						include: ['src/**/*.{test,spec}.{js,ts}'],
						exclude: ['src/**/*.svelte.{test,spec}.{js,ts}']
					}
				}
			]
		}
	};
});
