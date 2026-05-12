import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { ThemeProvider } from '@mui/material/styles'
import theme from '../services/theme'
import EmployeeListPage from '../pages/EmployeeListPage'
import type { EmployeePageResponse } from '../types/employee'

const mocks = vi.hoisted(() => ({
  listEmployees: vi.fn(),
  deleteEmployee: vi.fn(),
  createEmployee: vi.fn(),
  updateEmployee: vi.fn(),
}))

vi.mock('../services/api', () => mocks)

const mockEmployee = {
  id: 1,
  firstName: 'John',
  lastName: 'Doe',
  email: 'john.doe@company.com',
  jobTitle: 'Software Engineer',
  department: 'Engineering',
  country: 'USA',
  salary: 75000,
  createdAt: '2024-01-01T00:00:00',
  updatedAt: '2024-01-01T00:00:00',
}

const singleEmployeePage: EmployeePageResponse = {
  content: [mockEmployee],
  page: 0,
  size: 10,
  totalElements: 1,
  totalPages: 1,
}

const emptyPage: EmployeePageResponse = {
  content: [],
  page: 0,
  size: 10,
  totalElements: 0,
  totalPages: 0,
}

function renderWithProviders(ui: React.ReactElement) {
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  })
  return render(
    <QueryClientProvider client={queryClient}>
      <ThemeProvider theme={theme}>{ui}</ThemeProvider>
    </QueryClientProvider>,
  )
}

describe('EmployeeListPage', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('shows loading state initially', () => {
    renderWithProviders(<EmployeeListPage />)
    expect(screen.getByRole('progressbar')).toBeInTheDocument()
  })

  it('shows employees when data loads', async () => {
    mocks.listEmployees.mockResolvedValue(singleEmployeePage)
    renderWithProviders(<EmployeeListPage />)
    expect(await screen.findByText(/John Doe/, {}, { timeout: 5000 })).toBeInTheDocument()
    expect(screen.getByText('Software Engineer')).toBeInTheDocument()
  })

  it('shows empty state when no employees', async () => {
    mocks.listEmployees.mockResolvedValue(emptyPage)
    renderWithProviders(<EmployeeListPage />)
    expect(await screen.findByText('No employees found', {}, { timeout: 5000 })).toBeInTheDocument()
  })

  it('shows delete confirmation dialog', async () => {
    mocks.listEmployees.mockResolvedValue(singleEmployeePage)
    renderWithProviders(<EmployeeListPage />)
    expect(await screen.findByText(/John Doe/, {}, { timeout: 5000 })).toBeInTheDocument()
    const deleteButtons = screen.getAllByRole('button', { name: /delete/i })
    await userEvent.click(deleteButtons[0])
    expect(screen.getByText(/Are you sure/i)).toBeInTheDocument()
  })

  it('shows add employee dialog when clicking add button', async () => {
    mocks.listEmployees.mockResolvedValue(emptyPage)
    renderWithProviders(<EmployeeListPage />)
    expect(await screen.findByText('Employee Management', {}, { timeout: 5000 })).toBeInTheDocument()
    const addButton = screen.getByRole('button', { name: /add employee/i })
    await userEvent.click(addButton)
    expect(screen.getByRole('dialog')).toBeInTheDocument()
  })

  it('handles API error gracefully', async () => {
    mocks.listEmployees.mockRejectedValue(new Error('Network error'))
    renderWithProviders(<EmployeeListPage />)
    expect(await screen.findByText(/Failed to load employees/i, {}, { timeout: 5000 })).toBeInTheDocument()
  })
})
