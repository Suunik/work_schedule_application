import apiClient from "@/services/api.js";

export async function fetchCalendarEvents(employeeIds, employeesMap = {}, scheduleId = null) {
  if (!Array.isArray(employeeIds)) employeeIds = [employeeIds];
  const events = [];

  if (scheduleId) {
    let shifts = [];
    try {
      const shiftsRes = await apiClient.get(`/shifts/schedules/${scheduleId}`);
      shifts = shiftsRes.data || [];
    } catch (err) {
      console.warn(`No shifts found for schedule ${scheduleId}`, err);
      shifts = [];
    }

    if (employeeIds?.length === 1) {
      shifts = shifts.filter(shift => shift.employeeId === employeeIds[0]);
    }

    shifts.forEach(shift => {
      const employeeName = employeesMap[shift.employeeId] || "";
      events.push(mapShift(shift, employeeName));
    });

    for (const id of employeeIds) {
      let exemptions = [];
      try {
        const exemptionsRes = await apiClient.get(`/employees/${id}/work-exemptions`);
        exemptions = exemptionsRes.data || [];
      } catch (err) {
        console.warn(`No exemptions found for employee ${id}`, err);
        exemptions = [];
      }
      const employeeName = employeesMap[id] || "";
      events.push(...exemptions.map(ex => mapExemption(ex, employeeName)));
    }

  } else {
    // old behavior for all employee shifts
    for (const id of employeeIds) {
      const [shiftsRes, exemptionsRes] = await Promise.all([
        apiClient.get(`/shifts/employees/${id}`),
        apiClient.get(`/employees/${id}/work-exemptions`)
      ]);
      const employeeName = employeesMap[id] || "";

      events.push(
        ...((shiftsRes.data || []).map(shift => mapShift(shift, employeeName))),
        ...((exemptionsRes.data || []).map(ex => mapExemption(ex, employeeName)))
      );
    }
  }

  return events;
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