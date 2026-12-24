package dev.themobileapps.cp.action

import dev.themobileapps.cp.enums.DayOfWeek
import org.openxava.actions.OnChangePropertyBaseAction

class OnChangeEndTimeAction : OnChangePropertyBaseAction() {
    override fun execute() {
        val endDay: DayOfWeek? = view.getValue("endDay") as? DayOfWeek
        val endTime: String? = newValue as? String
        val startDay: DayOfWeek? = view.getValue("startDay") as? DayOfWeek
        val startTime: String? = view.getValue("startTime") as? String
        if (startDay != null && startTime != null && endDay != null && endTime != null) {
            if (startDay == endDay && startTime > endTime) {
                view.setValue("startTime", endTime)
            }
        }
    }
}