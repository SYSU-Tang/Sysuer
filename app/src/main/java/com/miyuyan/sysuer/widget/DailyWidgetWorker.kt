package com.miyuyan.sysuer.widget

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class DailyWidgetWorker(context: Context, workerParams: WorkerParameters) :
	Worker(context, workerParams) {
	override fun doWork(): Result {
		listOf(TomorrowClassWidget::class.java).forEach { widgetClass ->
			WidgetUpdateScheduler.broadcastUpdate(applicationContext, widgetClass)
		}
		return Result.success()
	}
}
