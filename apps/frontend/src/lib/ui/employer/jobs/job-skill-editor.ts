export type JobSkillRequirementLevel = 'REQUIRED' | 'PREFERRED' | 'NICE_TO_HAVE';

export interface JobSkillEntry {
	skillId: string;
	name: string;
	requirementLevel: JobSkillRequirementLevel;
}

export interface SkillSuggestion {
	id: string;
	name: string;
}

export const toJobSkillRequest = (skill: JobSkillEntry) => ({
	skillId: skill.skillId,
	requirementLevel: skill.requirementLevel
});
