export interface Competence {
  idCompetence?: number;
  nom: string;
  description?: string;
}

export interface EmployeCompetence {
  idEmployeCompetence?: number;
  idCompetence: number;
  nomCompetence: string;
  niveau: string;
  certification?: string;
  dateExpiration?: string;
}

export interface ServiceCompetence {
  idServiceCompetence?: number;
  idCompetence: number;
  nomCompetence: string;
  niveauMinimum: string;
  obligatoire: boolean;
}
