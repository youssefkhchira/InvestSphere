export interface Project {
  id: string;
  title: string;
  summary: string;
  description: string;
  category: string;
  targetAmount: string;
  currency: string;
  status: string;
  shariaReviewStatus: string;
}

export interface CreateProjectRequest {
  title: string;
  summary: string;
  description: string;
  category: string;
  targetAmount: number;
  currency: string;
}
