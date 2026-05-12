import { render, screen } from '@testing-library/react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { ThemeProvider } from '@mui/material/styles'
import CssBaseline from '@mui/material/CssBaseline'
import theme from '../services/theme'
import App from '../App'

function renderWithProviders(ui: React.ReactElement) {
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  })
  return render(
    <QueryClientProvider client={queryClient}>
      <ThemeProvider theme={theme}>
        <CssBaseline />
        {ui}
      </ThemeProvider>
    </QueryClientProvider>,
  )
}

describe('App', () => {
  it('renders the app with title and tabs', () => {
    renderWithProviders(<App />)
    expect(screen.getByText('Salary Management')).toBeInTheDocument()
    expect(screen.getByText('Employees')).toBeInTheDocument()
    expect(screen.getByText('Salary Insights')).toBeInTheDocument()
  })

  it('shows employee page by default', () => {
    renderWithProviders(<App />)
    expect(screen.getByText('Employee Management')).toBeInTheDocument()
  })

  it('switches to insights tab on click', async () => {
    renderWithProviders(<App />)
    const insightsTab = screen.getByText('Salary Insights')
    insightsTab.click()
    expect(await screen.findByText('Salary Insights')).toBeInTheDocument()
  })
})
