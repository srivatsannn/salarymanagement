import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Button,
  TextField,
  CircularProgress,
} from '@mui/material'
import { useState, useEffect } from 'react'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { createEmployee, updateEmployee } from '../services/api'
import type { Employee, EmployeeRequest } from '../types/employee'

interface EmployeeFormDialogProps {
  open: boolean
  employee: Employee | null
  onClose: () => void
}

export default function EmployeeFormDialog({ open, employee, onClose }: EmployeeFormDialogProps) {
  const queryClient = useQueryClient()
  const isEditing = employee !== null

  const [form, setForm] = useState<EmployeeRequest>({
    firstName: '',
    lastName: '',
    email: '',
    jobTitle: '',
    department: '',
    country: '',
    salary: 0,
  })
  const [errors, setErrors] = useState<Partial<Record<keyof EmployeeRequest, string>>>({})

  useEffect(() => {
    if (employee) {
      setForm({
        firstName: employee.firstName,
        lastName: employee.lastName,
        email: employee.email,
        jobTitle: employee.jobTitle,
        department: employee.department,
        country: employee.country,
        salary: employee.salary,
      })
    } else {
      setForm({ firstName: '', lastName: '', email: '', jobTitle: '', department: '', country: '', salary: 0 })
    }
    setErrors({})
  }, [employee, open])

  const mutation = useMutation({
    mutationFn: (data: EmployeeRequest) =>
      isEditing ? updateEmployee(employee!.id, data) : createEmployee(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['employees'] })
      onClose()
    },
  })

  const validate = (): boolean => {
    const newErrors: Partial<Record<keyof EmployeeRequest, string>> = {}
    if (!form.firstName.trim()) newErrors.firstName = 'First name is required'
    if (!form.lastName.trim()) newErrors.lastName = 'Last name is required'
    if (!form.email.trim()) newErrors.email = 'Email is required'
    else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) newErrors.email = 'Invalid email format'
    if (!form.jobTitle.trim()) newErrors.jobTitle = 'Job title is required'
    if (!form.department.trim()) newErrors.department = 'Department is required'
    if (!form.country.trim()) newErrors.country = 'Country is required'
    if (!form.salary || form.salary <= 0) newErrors.salary = 'Salary must be greater than 0'
    setErrors(newErrors)
    return Object.keys(newErrors).length === 0
  }

  const handleSubmit = () => {
    if (!validate()) return
    mutation.mutate(form)
  }

  const handleChange = (field: keyof EmployeeRequest) => (e: React.ChangeEvent<HTMLInputElement>) => {
    const value = field === 'salary' ? parseFloat(e.target.value) || 0 : e.target.value
    setForm((prev) => ({ ...prev, [field]: value }))
    if (errors[field]) setErrors((prev) => ({ ...prev, [field]: undefined }))
  }

  return (
    <Dialog open={open} onClose={onClose} maxWidth="sm" fullWidth>
      <DialogTitle>{isEditing ? 'Edit Employee' : 'Add Employee'}</DialogTitle>
      <DialogContent>
        <TextField label="First Name" fullWidth margin="dense" value={form.firstName}
          onChange={handleChange('firstName')} error={!!errors.firstName} helperText={errors.firstName} />
        <TextField label="Last Name" fullWidth margin="dense" value={form.lastName}
          onChange={handleChange('lastName')} error={!!errors.lastName} helperText={errors.lastName} />
        <TextField label="Email" fullWidth margin="dense" value={form.email}
          onChange={handleChange('email')} error={!!errors.email} helperText={errors.email} />
        <TextField label="Job Title" fullWidth margin="dense" value={form.jobTitle}
          onChange={handleChange('jobTitle')} error={!!errors.jobTitle} helperText={errors.jobTitle} />
        <TextField label="Department" fullWidth margin="dense" value={form.department}
          onChange={handleChange('department')} error={!!errors.department} helperText={errors.department} />
        <TextField label="Country" fullWidth margin="dense" value={form.country}
          onChange={handleChange('country')} error={!!errors.country} helperText={errors.country} />
        <TextField label="Salary" type="number" fullWidth margin="dense" value={form.salary || ''}
          onChange={handleChange('salary')} error={!!errors.salary} helperText={errors.salary}
          slotProps={{ htmlInput: { min: 0, step: 1000 } }} />
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose} disabled={mutation.isPending}>Cancel</Button>
        <Button onClick={handleSubmit} variant="contained" disabled={mutation.isPending}>
          {mutation.isPending ? <CircularProgress size={20} /> : isEditing ? 'Update' : 'Create'}
        </Button>
      </DialogActions>
    </Dialog>
  )
}
