package dk.rpix.launcher.interfaces

import dk.rpix.launcher.models.AppWidget

interface WidgetsFragmentListener {
    fun onWidgetLongPressed(appWidget: AppWidget)
}
