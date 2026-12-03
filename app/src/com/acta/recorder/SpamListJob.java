package com.acta.recorder;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;

/** Actualiza la lista pública de spam una vez al día, cuando hay internet. */
public class SpamListJob extends JobService {

    private static final int ID = 61_001;

    static void schedule(Context c) {
        JobScheduler js = c.getSystemService(JobScheduler.class);
        if (js == null) return;
        try {
            if (!SpamList.onlineEnabled(c)) { js.cancel(ID); return; }
            for (JobInfo ji : js.getAllPendingJobs()) if (ji.getId() == ID) return;
            js.schedule(new JobInfo.Builder(ID, new ComponentName(c, SpamListJob.class))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPeriodic(24L * 3600_000L)
                    .setPersisted(true)
                    .build());
        } catch (Throwable ignored) { }
    }

    @Override public boolean onStartJob(final JobParameters p) {
        new Thread(new Runnable() {
            @Override public void run() {
                boolean ok = !SpamList.onlineEnabled(SpamListJob.this) || SpamList.update(SpamListJob.this) >= 0;
                jobFinished(p, !ok);
            }
        }).start();
        return true;
    }

    @Override public boolean onStopJob(JobParameters p) { return true; }
}
