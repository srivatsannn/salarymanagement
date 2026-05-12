export interface Employee {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  jobTitle: string;
  department: string;
  country: string;
  salary: number;
  createdAt: string;
  updatedAt: string;
}

export interface EmployeeRequest {
  firstName: string;
  lastName: string;
  email: string;
  jobTitle: string;
  department: string;
  country: string;
  salary: number;
}

export interface EmployeePageResponse {
  content: Employee[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface CountrySalaryStats {
  country: string;
  employeeCount: number;
  minSalary: number;
  maxSalary: number;
  averageSalary: number;
}

export interface JobTitleSalaryStats {
  country: string;
  jobTitle: string;
  averageSalary: number;
}

export interface DepartmentStats {
  department: string;
  headCount: number;
  averageSalary: number;
}

export interface GlobalSalaryStats {
  minSalary: number;
  maxSalary: number;
  averageSalary: number;
  totalEmployees: number;
}
