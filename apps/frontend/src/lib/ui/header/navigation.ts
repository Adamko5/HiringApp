import type { HeaderModel, HeaderVariant } from './types';
import { authenticatedHeaderModel } from './authenticated/navigation';
import { unauthenticatedHeaderModel } from './unauthenticated/navigation';

export const headerModels: Record<HeaderVariant, HeaderModel> = {
	unauthenticated: unauthenticatedHeaderModel,
	authenticated: authenticatedHeaderModel
} as const;

export const resolveHeaderVariant = (isAuthenticated: boolean): HeaderVariant =>
	isAuthenticated ? 'authenticated' : 'unauthenticated';

export const resolveHeaderModel = (isAuthenticated: boolean): HeaderModel =>
	headerModels[resolveHeaderVariant(isAuthenticated)];
