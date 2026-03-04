package ru.bell.repository.fileDB.thread;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

@Deprecated
public class GetFileThread extends Thread {
/*
    private final static String FILE_CLIENT_SEQUENCE_TITLE = "client_sequence.txt";
    private final static String FILE_LEASING_CONTRACT_SEQUENCE_TITLE = "leasing_contract_sequence.txt";
    private final static String FILE_PAYMENT_SEQUENCE_TITLE = "payment_sequence.txt";

    private String threadTitle;
    private File file;
    private String title;

    public GetFileThread(String threadTitle, File file, String title) {
        this.threadTitle = threadTitle;
        this.file = file;
        this.title = title;
    }

    public String getThreadTitle() {
        return threadTitle;
    }

    public File getFile() {
        return file;
    }

    @Override
    public void run() {
        file = getFile(file, title);
        try {
            Thread.sleep(10000);
        } catch (InterruptedException exception) {
            System.out.println("Непредвиденное исключение в потоке " + this.threadTitle);
            exception.printStackTrace();
        }
    }

    private File getFile(File file, String title) {
        if (file == null) {
            try {
                file = new File(title);
                if (file.createNewFile()) {
                    System.out.println("Файл " + title + " создан");
                    try {
                        FileWriter fileWriter = new FileWriter(title);
                        BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);
                        if (
                                FILE_CLIENT_SEQUENCE_TITLE.equals(title) ||
                                        FILE_LEASING_CONTRACT_SEQUENCE_TITLE.equals(title) ||
                                        FILE_PAYMENT_SEQUENCE_TITLE.equals(title)
                        ) {
                            bufferedWriter.write("0");
                        } else {
                            bufferedWriter.write("[]");
                        }
                        bufferedWriter.close();
                    } catch (IOException ex) {
                        System.out.println("Неудачная запись в файл " + title);
                        ex.printStackTrace();
                    }
                } else {
                    System.out.println("Файл " + title + " уже существует");
                }
            } catch (IOException exception) {
                exception.printStackTrace();
            }
            return file;
        } else {
            return file;
        }
    }
*/
}
