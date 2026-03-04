package ru.bell.repository.jdbc.thread;

import ru.bell.repository.jdbc.JDBCManager;

@Deprecated
public class FileAndDBInitThread extends Thread {

    private JDBCManager jdbcManager;

    public FileAndDBInitThread(JDBCManager jdbcManager) {
        this.jdbcManager = jdbcManager;
    }

    @Override
    public void run() {
        //jdbcManager.createDB();
    }
}
