package com.coldchain.gui;

import java.awt.Component;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.SwingWorker;

/** Runs backend calls off the Event Dispatch Thread and reports failures in a dialog. */
final class Async {
    private Async() {}

    static <T> void run(Component owner, Callable<T> work, Consumer<T> onSuccess) { run(owner, work, onSuccess, null); }

    /** "after" runs on the EDT once the call has finished, whether it succeeded or failed. */
    static <T> void run(Component owner, Callable<T> work, Consumer<T> onSuccess, Runnable after) {
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return work.call(); }

            @Override protected void done() {
                try { onSuccess.accept(get()); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                catch (ExecutionException e) { Dialogs.error(owner, e.getCause() == null ? null : e.getCause().getMessage()); }
                finally { if (after != null) after.run(); }
            }
        }.execute();
    }
}
