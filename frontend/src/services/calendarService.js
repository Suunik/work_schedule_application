import apiClient from "@/services/api.js";

export async function fetchCalendarEvents(employeeId) {
    const [shiftsRes, exemptionsRes] = await Promise.all([
        apiClient.get(`/shifts/employees/${employeeId}`),
        apiClient.get(`/employees/${employeeId}/work-exemptions`)
    ])
    console.log('Exemptions:', exemptionsRes.data)

    return [
        ...shiftsRes.data.map(mapShift),
        ...exemptionsRes.data.map(mapExemption)
    ]
}

function mapShift(shift) {
    return {
        id: `shift-${shift.id}`,
        title: 'Shift',
        start: shift.startTime,
        end: shift.endTime,
        color: "#1f3698",
        extendedProps: {
            type: 'SHIFT',
            employeeId: shift.employeeId,
        },
    }
}

function mapExemption(ex) {
    return {
        id: `exemption-${ex.id}`,
        title: ex.exemptionReason,
        start: ex.startTime,
        end: ex.endTime,
        color: "#e02525",
        extendedProps: {
            type: 'EXEMPTION',
            employeeId: ex.employeeId,
        },
    }
}