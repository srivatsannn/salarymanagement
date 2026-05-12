import axios from 'axios';
import type {
  Employee,
  EmployeeRequest,
  EmployeePageResponse,
  CountrySalaryStats,
  JobTitleSalaryStats,
  DepartmentStats,
  GlobalSalaryStats,
} from '../types/employee';

const api = axios.create({
  baseURL: '/api/v1',
});

export async function listEmployees(params: {
  page?: number;
  size?: number;
  search?: string;
  country?: string;
  jobTitle?: string;
}): Promise<EmployeePageResponse> {
  const response = await api.get<EmployeePageResponse>('/employees', { params });
  return response.data;
}

export async function getEmployee(id: number): Promise<Employee> {
  const response = await api.get<Employee>(`/employees/${id}`);
  return response.data;
}

export async function createEmployee(data: EmployeeRequest): Promise<Employee> {
  const response = await api.post<Employee>('/employees', data);
  return response.data;
}

export async function updateEmployee(id: number, data: EmployeeRequest): Promise<Employee> {
  const response = await api.put<Employee>(`/employees/${id}`, data);
  return response.data;
}

export async function deleteEmployee(id: number): Promise<void> {
  await api.delete(`/employees/${id}`);
}

export async function getSalaryStatsByCountry(): Promise<CountrySalaryStats[]> {
  const response = await api.get<CountrySalaryStats[]>('/insights/salaries-by-country');
  return response.data;
}

export async function getAverageSalary(params?: {
  country?: string;
}): Promise<JobTitleSalaryStats[]> {
  const response = await api.get<JobTitleSalaryStats[]>('/insights/average-salary', { params });
  return response.data;
}

export async function getDepartmentStats(): Promise<DepartmentStats[]> {
  const response = await api.get<DepartmentStats[]>('/insights/departments');
  return response.data;
}

export async function getGlobalSalaryStats(): Promise<GlobalSalaryStats> {
  const response = await api.get<GlobalSalaryStats>('/insights/global');
  return response.data;
}
