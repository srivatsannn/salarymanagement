import { render, screen } from '@testing-library/react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { ThemeProvider } from '@mui/material/styles'
import theme from '../services/theme'
import InsightsPage from '../pages/InsightsPage'

const mocks = vi.hoisted(() => ({
  getGlobalSalaryStats: vi.fn(),
  getSalaryStatsByCountry: vi.fn(),
  getAverageSalary: vi.fn(),
  getDepartmentStats: vi.fn(),
}))

vi.mock('../services/api', () => mocks)

const mockGlobalStats = {
  minSalary: 30000,
  maxSalary: 200000,
  averageSalary: 85000,
  totalEmployees: 100,
}

const mockCountryStats = [
  { country: 'USA', employeeCount: 50, minSalary: 30000, maxSalary: 200000, averageSalary: 95000 },
  { country: 'India', employeeCount: 30, minSalary: 20000, maxSalary: 150000, averageSalary: 65000 },
]

const mockAvgSalary = [
  { country: 'USA', jobTitle: 'Software Engineer', averageSalary: 95000 },
  { country: 'USA', jobTitle: 'Manager', averageSalary: 120000 },
]

const mockDeptStats = [
  { department: 'Engineering', headCount: 30, averageSalary: 95000 },
  { department: 'Sales', headCount: 20, averageSalary: 80000 },
]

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

describe('InsightsPage', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('shows loading state initially', () => {
    mocks.getGlobalSalaryStats.mockReturnValue(new Promise(() => {}))
    mocks.getSalaryStatsByCountry.mockReturnValue(new Promise(() => {}))
    renderWithProviders(<InsightsPage />)
    expect(screen.getByRole('progressbar')).toBeInTheDocument()
  })

  it('shows global stats cards when data loads', async () => {
    mocks.getGlobalSalaryStats.mockResolvedValue(mockGlobalStats)
    mocks.getSalaryStatsByCountry.mockResolvedValue(mockCountryStats)
    mocks.getAverageSalary.mockResolvedValue(mockAvgSalary)
    mocks.getDepartmentStats.mockResolvedValue(mockDeptStats)

    renderWithProviders(<InsightsPage />)

    expect(await screen.findByText('Salary Insights', {}, { timeout: 5000 })).toBeInTheDocument()
    expect(screen.getByText('Total Employees')).toBeInTheDocument()
    expect(screen.getByText('100')).toBeInTheDocument()
    expect(screen.getAllByText('Average Salary').length).toBeGreaterThanOrEqual(1)
    expect(screen.getByText('Minimum Salary')).toBeInTheDocument()
    expect(screen.getByText('Maximum Salary')).toBeInTheDocument()
  })

  it('shows country salary chart section', async () => {
    mocks.getGlobalSalaryStats.mockResolvedValue(mockGlobalStats)
    mocks.getSalaryStatsByCountry.mockResolvedValue(mockCountryStats)
    mocks.getAverageSalary.mockResolvedValue(mockAvgSalary)
    mocks.getDepartmentStats.mockResolvedValue(mockDeptStats)

    renderWithProviders(<InsightsPage />)

    expect(await screen.findByText('Salaries by Country', {}, { timeout: 5000 })).toBeInTheDocument()
  })

  it('shows department stats table', async () => {
    mocks.getGlobalSalaryStats.mockResolvedValue(mockGlobalStats)
    mocks.getSalaryStatsByCountry.mockResolvedValue(mockCountryStats)
    mocks.getAverageSalary.mockResolvedValue(mockAvgSalary)
    mocks.getDepartmentStats.mockResolvedValue(mockDeptStats)

    renderWithProviders(<InsightsPage />)

    expect(await screen.findByText('Department Statistics', {}, { timeout: 5000 })).toBeInTheDocument()
    expect(screen.getByText('Engineering')).toBeInTheDocument()
    expect(screen.getByText('Sales')).toBeInTheDocument()
  })

  it('shows average salary chart section', async () => {
    mocks.getGlobalSalaryStats.mockResolvedValue(mockGlobalStats)
    mocks.getSalaryStatsByCountry.mockResolvedValue(mockCountryStats)
    mocks.getAverageSalary.mockResolvedValue(mockAvgSalary)
    mocks.getDepartmentStats.mockResolvedValue(mockDeptStats)

    renderWithProviders(<InsightsPage />)

    expect(await screen.findByText('Average Salary by Job Title', {}, { timeout: 5000 })).toBeInTheDocument()
  })

  it('handles API error', async () => {
    mocks.getGlobalSalaryStats.mockResolvedValue(mockGlobalStats)
    mocks.getSalaryStatsByCountry.mockRejectedValue(new Error('Failed to fetch'))
    mocks.getAverageSalary.mockResolvedValue(mockAvgSalary)
    mocks.getDepartmentStats.mockResolvedValue(mockDeptStats)

    renderWithProviders(<InsightsPage />)

    expect(await screen.findByText(/Failed to load country salary stats/i, {}, { timeout: 5000 })).toBeInTheDocument()
  })
})
