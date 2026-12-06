export type ProfileSettingItem = {
	label: string;
	description: string;
	richDescription?: boolean;
};

export type ProfileOverviewCard = {
	eyebrow: string;
	title: string;
	description: string;
};

export type ProfileSettingsSection = {
	title: string;
	summary: string;
	items: ReadonlyArray<ProfileSettingItem>;
};

export type WorkspaceProfileModel = {
	profileEyebrow: string;
	profileTitle: string;
	roleLabel: string;
	accountDescription: string;
	dashboardHref: string;
	dashboardLabel: string;
	overviewCards: ReadonlyArray<ProfileOverviewCard>;
	settings: {
		eyebrow: string;
		title: string;
		description: string;
		sections: ReadonlyArray<ProfileSettingsSection>;
	};
};
