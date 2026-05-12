import { useState } from 'react'
import { AppBar, Box, Tab, Tabs, Toolbar, Typography, Container } from '@mui/material'
import PeopleIcon from '@mui/icons-material/People'
import BarChartIcon from '@mui/icons-material/BarChart'
import EmployeeListPage from './pages/EmployeeListPage'
import InsightsPage from './pages/InsightsPage'

function TabPanel({ children, value, index }: { children: React.ReactNode; value: number; index: number }) {
  return (
    <div role="tabpanel" hidden={value !== index}>
      {value === index && <Box sx={{ py: 3 }}>{children}</Box>}
    </div>
  )
}

function App() {
  const [tabValue, setTabValue] = useState(0)

  return (
    <Box sx={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      <AppBar position="static">
        <Toolbar>
          <Typography variant="h6" sx={{ flexGrow: 1 }}>
            Salary Management
          </Typography>
        </Toolbar>
        <Tabs
          value={tabValue}
          onChange={(_, v) => setTabValue(v)}
          textColor="inherit"
          indicatorColor="secondary"
          sx={{ px: 2 }}
        >
          <Tab icon={<PeopleIcon />} label="Employees" />
          <Tab icon={<BarChartIcon />} label="Salary Insights" />
        </Tabs>
      </AppBar>
      <Container maxWidth="lg" sx={{ flexGrow: 1 }}>
        <TabPanel value={tabValue} index={0}>
          <EmployeeListPage />
        </TabPanel>
        <TabPanel value={tabValue} index={1}>
          <InsightsPage />
        </TabPanel>
      </Container>
    </Box>
  )
}

export default App
