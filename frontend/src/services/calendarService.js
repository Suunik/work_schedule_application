import apiClient from "@/services/api.js";

export async function fetchCalendarEvents(employeeIds, employeesMap = {}) {
    if (!Array.isArray(employeeIds)) employeeIds = [employeeIds];
    const events = []

    for (const id of employeeIds) {
        const [shiftsRes, exemptionsRes] = await Promise.all([
            apiClient.get(`/shifts/employees/${id}`),
            apiClient.get(`/employees/${id}/work-exemptions`)
        ]);
        const employeeName = employeesMap[id] || ""

        events.push(
            ...shiftsRes.data.map(shift => mapShift(shift, employeeName)),
            ...exemptionsRes.data.map(ex => mapExemption(ex, employeeName))
        );
    }

    return events
}

function mapShift(shift, employeeName) {
    let title = "Shift"

    if (employeeName) {
        title += ` - ${employeeName}`
    }
    return {
        id: `shift-${shift.id}`,
        title,
        start: shift.startTime,
        end: shift.endTime,
        color: "#1f3698",
        extendedProps: {
            type: 'SHIFT',
            employeeId: shift.employeeId,
        },
    }
}

function mapExemption(ex, employeeName) {
    let title = ex.exemptionReason

    if (employeeName) {
        title += ` - ${employeeName}`
    }
    return {
        id: `exemption-${ex.id}`,
        title,
        start: ex.startTime,
        end: ex.endTime,
        color: "#e02525",
        extendedProps: {
            type: 'EXEMPTION',
            employeeId: ex.employeeId,
        },
    }
}