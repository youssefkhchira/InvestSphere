import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CreateProjectRequest, Project } from './project.models';

@Injectable({ providedIn: 'root' })
export class ProjectsService {
  constructor(private readonly http: HttpClient) {}

  list(): Observable<Project[]> {
    return this.http.get<Project[]>('/api/v1/projects');
  }

  mine(): Observable<Project[]> {
    return this.http.get<Project[]>('/api/v1/projects/mine');
  }

  create(request: CreateProjectRequest): Observable<Project> {
    return this.http.post<Project>('/api/v1/projects', request);
  }

  submit(id: string): Observable<Project> {
    return this.http.post<Project>(`/api/v1/projects/${encodeURIComponent(id)}/submit`, {});
  }
}
