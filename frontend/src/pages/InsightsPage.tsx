import { useState } from 'react'
import {
  Box,
  Typography,
  Card,
  CardContent,
  Grid,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  Alert,
  CircularProgress,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
} from '@mui/material'
import { useQuery } from '@tanstack/react-query'
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
} from 'recharts'
import {
  getGlobalSalaryStats,
  getSalaryStatsByCountry,
  getAverageSalary,
  getDepartmentStats,
} from '../services/api'

function formatSalary(salary: number): string {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', minimumFractionDigits: 0 }).format(salary)
}

export default function InsightsPage() {
  const [selectedCountry, setSelectedCountry] = useState<string>('')

  const globalStatsQuery = useQuery({
    queryKey: ['insights', 'global'],
    queryFn: getGlobalSalaryStats,
  })

  const countryStatsQuery = useQuery({
    queryKey: ['insights', 'countries'],
    queryFn: getSalaryStatsByCountry,
  })

  const avgSalaryQuery = useQuery({
    queryKey: ['insights', 'avg-salary', selectedCountry],
    queryFn: () => getAverageSalary({ country: selectedCountry || undefined }),
  })

  const deptStatsQuery = useQuery({
    queryKey: ['insights', 'departments'],
    queryFn: getDepartmentStats,
  })

  const isLoading = globalStatsQuery.isLoading || countryStatsQuery.isLoading

  if (isLoading) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', py: 8 }}>
        <CircularProgress />
      </Box>
    )
  }

  const countrySalaryChartData = (countryStatsQuery.data || []).map((c) => ({
    name: c.country,
    'Avg Salary': c.averageSalary,
    'Min Salary': c.minSalary,
    'Max Salary': c.maxSalary,
  }))

  const avgSalaryChartData = (avgSalaryQuery.data || [])
    .filter((item) => item.averageSalary > 0)
    .map((item) => ({
      name: item.jobTitle.length > 20 ? item.jobTitle.slice(0, 18) + '...' : item.jobTitle,
      fullName: item.jobTitle,
      'Avg Salary': item.averageSalary,
    }))

  const allCountries = [...new Set((countryStatsQuery.data || []).map((c) => c.country))].sort()

  return (
    <Box>
      <Typography variant="h4" sx={{ mb: 3 }}>Salary Insights</Typography>

      {globalStatsQuery.data && (
        <Grid container spacing={2} sx={{ mb: 3 }}>
          <Grid size={{ xs: 12, sm: 6, md: 3 }}>
            <Card>
              <CardContent>
                <Typography color="text.secondary" variant="body2">Total Employees</Typography>
                <Typography variant="h4">{globalStatsQuery.data.totalEmployees.toLocaleString()}</Typography>
              </CardContent>
            </Card>
          </Grid>
          <Grid size={{ xs: 12, sm: 6, md: 3 }}>
            <Card>
              <CardContent>
                <Typography color="text.secondary" variant="body2">Average Salary</Typography>
                <Typography variant="h4" color="primary">{formatSalary(globalStatsQuery.data.averageSalary)}</Typography>
              </CardContent>
            </Card>
          </Grid>
          <Grid size={{ xs: 12, sm: 6, md: 3 }}>
            <Card>
              <CardContent>
                <Typography color="text.secondary" variant="body2">Minimum Salary</Typography>
                <Typography variant="h4" color="success.main">{formatSalary(globalStatsQuery.data.minSalary)}</Typography>
              </CardContent>
            </Card>
          </Grid>
          <Grid size={{ xs: 12, sm: 6, md: 3 }}>
            <Card>
              <CardContent>
                <Typography color="text.secondary" variant="body2">Maximum Salary</Typography>
                <Typography variant="h4" color="error.main">{formatSalary(globalStatsQuery.data.maxSalary)}</Typography>
              </CardContent>
            </Card>
          </Grid>
        </Grid>
      )}

      {countryStatsQuery.isError && (
        <Alert severity="error" sx={{ mb: 2 }}>Failed to load country salary stats</Alert>
      )}

      <Paper sx={{ p: 2, mb: 3 }}>
        <Typography variant="h6" sx={{ mb: 2 }}>Salaries by Country</Typography>
        {countrySalaryChartData.length > 0 ? (
          <ResponsiveContainer width="100%" height={350}>
            <BarChart data={countrySalaryChartData} margin={{ top: 5, right: 30, left: 20, bottom: 60 }}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="name" angle={-45} textAnchor="end" height={80} interval={0} />
              <YAxis tickFormatter={(v) => `$${(v / 1000).toFixed(0)}k`} />
              <Tooltip formatter={(value: number) => formatSalary(value)} />
              <Bar dataKey="Avg Salary" fill="#1976d2" />
            </BarChart>
          </ResponsiveContainer>
        ) : (
          <Typography color="text.secondary" sx={{ py: 4, textAlign: 'center' }}>No data available</Typography>
        )}
      </Paper>

      <Paper sx={{ p: 2, mb: 3 }}>
        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
          <Typography variant="h6">Average Salary by Job Title</Typography>
          <FormControl size="small" sx={{ minWidth: 200 }}>
            <InputLabel>Country</InputLabel>
            <Select
              value={selectedCountry}
              label="Country"
              onChange={(e) => setSelectedCountry(e.target.value)}
            >
              <MenuItem value="">All Countries</MenuItem>
              {allCountries.map((c) => (
                <MenuItem key={c} value={c}>{c}</MenuItem>
              ))}
            </Select>
          </FormControl>
        </Box>
        {avgSalaryChartData.length > 0 ? (
          <ResponsiveContainer width="100%" height={400}>
            <BarChart data={avgSalaryChartData} margin={{ top: 5, right: 30, left: 20, bottom: 100 }}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="name" angle={-45} textAnchor="end" height={120} interval={0}
                tick={(props) => {
                  const { x, y, payload } = props
                  return (
                    <text x={x} y={y} dy={10} textAnchor="end" fontSize={10} transform={`rotate(-45 ${x} ${y})`}>
                      {payload.value}
                    </text>
                  )
                }}
              />
              <YAxis tickFormatter={(v) => `$${(v / 1000).toFixed(0)}k`} />
              <Tooltip
                formatter={(value: number) => formatSalary(value)}
                labelFormatter={(label, payload) => payload?.[0]?.payload?.fullName || label}
              />
              <Bar dataKey="Avg Salary" fill="#2e7d32" />
            </BarChart>
          </ResponsiveContainer>
        ) : (
          <Typography color="text.secondary" sx={{ py: 4, textAlign: 'center' }}>No data available</Typography>
        )}
      </Paper>

      <Paper sx={{ p: 2 }}>
        <Typography variant="h6" sx={{ mb: 2 }}>Department Statistics</Typography>
        {deptStatsQuery.isLoading ? (
          <CircularProgress />
        ) : deptStatsQuery.data && deptStatsQuery.data.length > 0 ? (
          <TableContainer>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Department</TableCell>
                  <TableCell align="right">Head Count</TableCell>
                  <TableCell align="right">Average Salary</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {deptStatsQuery.data.map((dept) => (
                  <TableRow key={dept.department} hover>
                    <TableCell>{dept.department}</TableCell>
                    <TableCell align="right">{dept.headCount.toLocaleString()}</TableCell>
                    <TableCell align="right">{formatSalary(dept.averageSalary)}</TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        ) : (
          <Typography color="text.secondary" sx={{ py: 4, textAlign: 'center' }}>No data available</Typography>
        )}
      </Paper>
    </Box>
  )
}
