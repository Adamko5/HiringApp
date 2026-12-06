type AppSession = import('$lib/auth/session').AppSession;
type Language = import('$i18n/languages').Language;
type Catalog = import('$i18n/messages').Catalog;

declare global {
	namespace App {
		interface PageData {
			appName?: string;
			session: AppSession;
			lang: Language;
			catalog: Catalog;
		}
		interface Locals {
			session: AppSession;
			lang: Language;
			catalog: Catalog;
		}
	}
}

export {};
