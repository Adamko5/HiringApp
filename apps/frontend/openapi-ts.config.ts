import { defineConfig } from '@hey-api/openapi-ts';

const services = ['auth', 'candidate', 'employer', 'matching', 'notification', 'gateway', 'storage'] as const;

type ServiceName = (typeof services)[number];

const createPlugins = () => [
	'@hey-api/typescript',
	{
		name: '@hey-api/client-fetch',
		runtimeConfigPath: '../../runtime.ts',
		throwOnError: true
	},
	{
		name: '@hey-api/sdk',
		client: '@hey-api/client-fetch',
		validator: true,
		operations: 'flat',
		paramsStructure: 'grouped'
	},
	{
		name: '@hey-api/schemas',
		type: 'json'
	},
	{
		name: 'zod',
		requests: true,
		responses: true,
		definitions: true,
		metadata: true
	},
	{
		name: '@tanstack/svelte-query',
		queryOptions: true,
		queryKeys: {
			tags: true
		},
		infiniteQueryOptions: true,
		infiniteQueryKeys: {
			tags: true
		},
		mutationOptions: true
	}
];

const createConfig = (service: ServiceName) => ({
	input: `../../.openapi/${service}.openapi.yaml`,
	output: {
		path: `./src/lib/api/generated/${service}`,
		postProcess: ['prettier']
	},
	plugins: createPlugins()
});

export default defineConfig(services.map(createConfig));
