package ru.bell.repository.fileDB;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.bell.dto.CarCriteria;
import ru.bell.dto.ClientCriteria;
import ru.bell.entity.*;
import ru.bell.repository.CarRepository;
import ru.bell.repository.ClientRepository;
import ru.bell.repository.LeasingContractRepository;
import ru.bell.repository.PaymentRepository;
import ru.bell.repository.fileDB.thread.GetFileThread;
import ru.bell.repository.fileDB.thread.PaymentThread;
import ru.bell.repository.fileDB.thread.WriteInFileChangeCarStatusThread;
import ru.bell.repository.fileDB.thread.WriteInFileDaemonThread;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Deprecated
public class FileManager /*implements CarRepository, ClientRepository, LeasingContractRepository, PaymentRepository*/ {

    /*
    private final static String FILE_CAR_TITLE = "car.txt";
    private final static String FILE_CLIENT_TITLE = "client.txt";
    private final static String FILE_LEASING_CONTRACT_TITLE = "leasing_contract.txt";
    private final static String FILE_PAYMENT_TITLE = "payment.txt";
    private final static String FILE_CLIENT_SEQUENCE_TITLE = "client_sequence.txt";
    private final static String FILE_LEASING_CONTRACT_SEQUENCE_TITLE = "leasing_contract_sequence.txt";
    private final static String FILE_PAYMENT_SEQUENCE_TITLE = "payment_sequence.txt";

    private File fileCar;
    private File fileClient;
    private File fileLeasingContract;
    private File filePayment;
    private File fileClientSequence;
    private File fileLeasingContractSequence;
    private File filePaymentSequence;

    private ObjectMapper objectMapper;
    private static FileManager fileManager;

    private WriteInFileType writeInFileType;
    private List<Car> carListWhenWriteInFile;
    private List<Client> clientListWhenWriteInFile;
    private List<LeasingContract> leasingContractListWhenWriteInFile;
    private List<Payment> paymentListWhenWriteInFile;
    private Integer clientSequenceWhenWriteInFile;
    private Integer paymentSequenceWhenWriteInFile;
    private Integer leasingContractSequenceWhenWriteInFile;


    private GetFileThread getFileThreadCar;
    private GetFileThread getFileThreadClient;
    private GetFileThread getFileThreadLeasingContract;
    private GetFileThread getFileThreadPayment;
    private GetFileThread getFileThreadClientSequence;
    private GetFileThread getFileThreadLeasingContractSequence;
    private GetFileThread getFileThreadPaymentSequence;

    private WriteInFileDaemonThread writeInFileDaemonThread;

    private volatile boolean availableWriteInFile = false;

    private FileManager() {
        getFileThreadCar =
                new GetFileThread("getFileThreadCar", fileCar, FILE_CAR_TITLE);
        getFileThreadClient =
                new GetFileThread("getFileThreadClient", fileClient, FILE_CLIENT_TITLE);
        getFileThreadLeasingContract =
                new GetFileThread("getFileThreadLeasingContract", fileLeasingContract, FILE_LEASING_CONTRACT_TITLE);
        getFileThreadPayment =
                new GetFileThread("getFileThreadPayment", filePayment, FILE_PAYMENT_TITLE);
        getFileThreadClientSequence =
                new GetFileThread("getFileThreadClientSequence", fileClientSequence, FILE_CLIENT_SEQUENCE_TITLE);
        getFileThreadLeasingContractSequence =
                new GetFileThread("getFileThreadLeasingContractSequence", fileLeasingContractSequence, FILE_LEASING_CONTRACT_SEQUENCE_TITLE);
        getFileThreadPaymentSequence =
                new GetFileThread("getFileThreadPaymentSequence", filePaymentSequence, FILE_PAYMENT_SEQUENCE_TITLE);

        getFileThreadCar.start();
        getFileThreadClient.start();
        getFileThreadLeasingContract.start();
        getFileThreadPayment.start();
        getFileThreadClientSequence.start();
        getFileThreadLeasingContractSequence.start();
        getFileThreadPaymentSequence.start();

        writeInFileType = WriteInFileType.CAR_LIST;
        writeInFileDaemonThread = new WriteInFileDaemonThread(this);
        writeInFileDaemonThread.setDaemon(true);
        writeInFileDaemonThread.setName("writeInFileDaemonThread");
        writeInFileDaemonThread.start();

        objectMapper = new ObjectMapper();
    }

    public static FileManager getInstance() {
        if (fileManager == null) {
            fileManager = new FileManager();
        }
        return fileManager;
    }

    @Override
    public synchronized Car saveCar(Car car) {
        checkIfAllGetFileThreadsAreNotAlive();
        if (availableWriteInFile) {
            System.out.println("Ещё не окончена запись в файл");
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        try {
            List<Car> carList = objectMapper.readValue(fileCar, List.class);
            carList.add(car);
            availableWriteInFile = true;
            carListWhenWriteInFile = carList;
            writeInFileType = WriteInFileType.CAR_LIST;
            notifyAll();
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
        return car;
    }

    @Override
    public List<Car> findAllCar() {
        checkIfAllGetFileThreadsAreNotAlive();
        List<Car> carList;
        try {
            carList = objectMapper.readValue(fileCar, new TypeReference<List<Car>>(){});
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
        return carList;
    }

    @Override
    public List<Car> findAllByCarStatus(CarStatus carStatus) {
        checkIfAllGetFileThreadsAreNotAlive();
        List<Car> carList;
        try {
            carList = objectMapper.readValue(fileCar, new TypeReference<List<Car>>(){});
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
        return carList.stream()
                .filter(c -> CarStatus.AVAILABLE.equals(c.getCarStatus()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Car> findAllByCriteriaCar(CarCriteria carCriteria) {
        checkIfAllGetFileThreadsAreNotAlive();
        List<Car> carList;
        try {
            carList = objectMapper.readValue(fileCar, new TypeReference<List<Car>>(){});
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
        return carList.stream()
                .filter(c -> {
                    boolean result = true;
                    if (carCriteria != null) {
                        if (carCriteria.getBrand() != null && !carCriteria.getBrand().isBlank()) {
                            result = result && carCriteria.getBrand().equals(c.getBrand());
                        }
                        if (carCriteria.getModel() != null && !carCriteria.getModel().isBlank()) {
                            result = result && carCriteria.getModel().equals(c.getModel());
                        }
                        if (carCriteria.getYear() != null && !carCriteria.getYear().equals(0)) {
                            result = result && carCriteria.getYear().equals(c.getYear());
                        }
                    }
                    return result;
                })
                .collect(Collectors.toList());
    }

    @Override
    public synchronized void changeCarStatus(String vin, CarStatus newStatus) {
        checkIfAllGetFileThreadsAreNotAlive();
        if (availableWriteInFile) {
            System.out.println("Ещё не окончена запись в файл");
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        List<Car> carList;
        try {
            carList = objectMapper.readValue(fileCar, new TypeReference<List<Car>>(){});
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
        carList = carList.stream()
                .map(c -> {
                    if (c.getVin().equals(vin)) {
                        c.setCarStatus(newStatus);
                    }
                    return c;
                })
                .collect(Collectors.toList());
        availableWriteInFile = true;
        carListWhenWriteInFile = carList;
        writeInFileType = WriteInFileType.CAR_LIST;
        notifyAll();
    }

    @Override
    public void deleteCar(CarCriteria carCriteria) {
        //
    }

    @Override
    public synchronized Client saveClient(Client client) {
        checkIfAllGetFileThreadsAreNotAlive();
        if (availableWriteInFile) {
            System.out.println("Ещё не окончена запись в файл");
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        Integer id = 0;
        try {
            //Увеличиваем счетчик для id
            id = objectMapper.readValue(fileClientSequence, new TypeReference<Integer>(){});
            ++id;
            client.setId(id);
            List<Client> clientList = objectMapper.readValue(fileClient, List.class);
            clientList.add(client);
            //Записываем клиента в бд, проставив ему значение из счетчика. Записываем счетчик в бд.
            availableWriteInFile = true;
            clientSequenceWhenWriteInFile = id;
            clientListWhenWriteInFile = clientList;
            writeInFileType = WriteInFileType.CLIENT_LIST;
            notifyAll();
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
        return client;
    }

    @Override
    public List<Client> findAllClient() {
        checkIfAllGetFileThreadsAreNotAlive();
        List<Client> clientList;
        try {
            clientList = objectMapper.readValue(fileClient, new TypeReference<List<Client>>(){});
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
        return clientList;
    }

    @Override
    public List<Client> findAllClientByCriteriaClient(ClientCriteria clientCriteria) {
        checkIfAllGetFileThreadsAreNotAlive();
        List<Client> clientList;
        try {
            clientList = objectMapper.readValue(fileClient, new TypeReference<List<Client>>(){});
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
        return clientList.stream()
                .filter(c -> {
                    boolean result = true;
                    if (clientCriteria != null) {
                        if (clientCriteria.getFio() != null && !clientCriteria.getFio().isBlank()) {
                            result = result && clientCriteria.getFio().equals(c.getFio());
                        }
                        if (clientCriteria.getPassport() != null && !clientCriteria.getPassport().isBlank()) {
                            result = result && clientCriteria.getPassport().equals(c.getPassport());
                        }
                    }
                    return result;
                })
                .collect(Collectors.toList());
    }

    @Override
    public void deleteClient(ClientCriteria clientCriteria) {
        //
    }

    @Override
    public synchronized LeasingContract saveLeasingContract(LeasingContract leasingContract) {
        checkIfAllGetFileThreadsAreNotAlive();
        if (availableWriteInFile) {
            System.out.println("Ещё не окончена запись в файл");
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        List<LeasingContract> leasingContractFromDBList;
        try {
            leasingContractFromDBList = objectMapper.readValue(fileLeasingContract, new TypeReference<List<LeasingContract>>(){});
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
        Optional<LeasingContract> leasingContractOptional = leasingContractFromDBList.stream()
                .filter(s -> s.getNumber().equals(leasingContract.getNumber()))
                .findFirst();
        if (leasingContractOptional.isPresent()) {
            throw new RuntimeException("Данные уже имеются в бд, нельзя добавить новую запись");
        } else {
            Integer numberLeasingContract = null;
            try {
                //Увеличиваем счетчик для numberLeasingContract
                numberLeasingContract =
                        objectMapper.readValue(fileLeasingContractSequence, new TypeReference<Integer>(){});
                ++numberLeasingContract;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            leasingContract.setNumber(numberLeasingContract);
            //Получение клиента
            List<Client> clientFromDBList = new ArrayList<>();
            try {
                clientFromDBList = objectMapper.readValue(fileClient, new TypeReference<List<Client>>() {});
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            Client client = leasingContract.getClient();
            Optional<Client> clientOptional = clientFromDBList.stream()
                    .filter(c -> {
                        boolean result = true;
                        boolean flag = false;
                        if (client.getId() != null) {
                            result = result && client.getId().equals(c.getId());
                            flag = true;
                        }
                        if (client.getPassport() != null && !client.getPassport().isBlank()) {
                            result = result && client.getPassport().equals(c.getPassport());
                            flag = true;
                        }
                        if (client.getPhone() != null && !client.getPhone().isBlank()) {
                            result = result && client.getPhone().equals(c.getPhone());
                            flag = true;
                        }
                        if (client.getFio() != null && !client.getFio().isBlank()) {
                            result = result && client.getFio().equals(c.getFio());
                            flag = true;
                        }
                        if (!flag) {
                            result = false;
                        }
                        return result;
                    })
                    .findFirst();
            if (clientOptional.isPresent()) {
                leasingContract.setClient(clientOptional.get());
            } else {
                throw new RuntimeException("Нет такого пользователя");
            }
            //Получение автомобиля
            List<Car> carFromDBList = new ArrayList<>();
            try {
                carFromDBList = objectMapper.readValue(fileCar, new TypeReference<List<Car>>() {});
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            Car car = leasingContract.getCar();
            Optional<Car> carOptional = carFromDBList.stream()
                    .filter(c -> {
                        boolean result = true;
                        boolean flag = false;
                        if (car.getVin() != null && !car.getVin().isBlank()) {
                            result = result && car.getVin().equals(c.getVin());
                            flag = true;
                        }
                        if (c.getCarStatus().equals(CarStatus.IN_LEASING) || !flag) {
                            result = false;
                        }
                        return result;
                    })
                    .findFirst();
            if (carOptional.isPresent()) {
                Car carFromOptional = carOptional.get();
                carFromOptional.setCarStatus(CarStatus.IN_LEASING);
                leasingContract.setCar(carFromOptional);
            } else {
                throw new RuntimeException("Нет такого автомобиля");
            }
            //Заполнение платежей
            List<Payment> paymentList = new ArrayList<>();
            BigDecimal sumPerMonth = leasingContract.calculatePaymentPerMonth();
            List<Payment> paymentFromDBList = new ArrayList<>();
            try {
                paymentFromDBList = objectMapper.readValue(filePayment, new TypeReference<List<Payment>>(){});
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            int numberPayment;
            try {
                numberPayment = objectMapper.readValue(filePaymentSequence, new TypeReference<Integer>(){});
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            for (int i = 0; i < leasingContract.getPeriodInMonths(); ++i) {
                ++numberPayment;
                Payment payment = new Payment(
                        numberPayment,
                        sumPerMonth,
                        PaymentStatus.NOT_PAID,
                        numberLeasingContract);
                paymentFromDBList.add(payment);
                paymentList.add(payment);
            }
            leasingContract.setPaymentList(paymentList);
            leasingContractFromDBList.add(leasingContract);
            //Сохранение платежей и котракта в бд. Сохранение счетчика в бд.
            availableWriteInFile = true;
            paymentSequenceWhenWriteInFile = numberPayment;
            leasingContractSequenceWhenWriteInFile = numberLeasingContract;
            leasingContractListWhenWriteInFile = leasingContractFromDBList;
            paymentListWhenWriteInFile = paymentFromDBList;
            writeInFileType = WriteInFileType.LEASING_CONTRACT_LIST_AND_PAYMENT_LIST;
            notifyAll();

            WriteInFileChangeCarStatusThread writeInFileChangeCarStatusThread =
                    new WriteInFileChangeCarStatusThread(this, leasingContract.getCar().getVin(), CarStatus.IN_LEASING);
            writeInFileChangeCarStatusThread.start();
        }
        return leasingContract;
    }

    @Override
    public LeasingContract findByNumber(Integer number) {
        checkIfAllGetFileThreadsAreNotAlive();
        List<LeasingContract> leasingContractList;
        try {
            leasingContractList =
                    objectMapper.readValue(fileLeasingContract, new TypeReference<List<LeasingContract>>(){});
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
        Optional<LeasingContract> leasingContract = leasingContractList.stream()
                .filter(c -> c.getNumber().equals(number))
                .filter(c -> c.getLeasingContractStatus().equals(LeasingContractStatus.ACTIVE))
                .findFirst();
        return leasingContract.orElse(null);
    }

    @Override
    public List<LeasingContract> findAllByClientNumber(Integer numberOfClient) {
        checkIfAllGetFileThreadsAreNotAlive();
        List<LeasingContract> leasingContractList;
        try {
            leasingContractList =
                    objectMapper.readValue(fileLeasingContract, new TypeReference<List<LeasingContract>>(){});
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
        return leasingContractList.stream()
                .filter(c -> c.getClient().getId().equals(numberOfClient))
                .collect(Collectors.toList());
    }

    @Override
    public void closeContract(Integer id) {
        //
    }

    @Override
    public synchronized void saveByNumberOfLeasingContractAndNumberOfPayment (
            Integer numberOfLeasingContract, Integer numberOfPayment, BigDecimal sumOfMoney) {
        PaymentThread paymentThread = new PaymentThread(this,
                numberOfLeasingContract, numberOfPayment, sumOfMoney);
        paymentThread.setUncaughtExceptionHandler((t, e) -> {
            e.printStackTrace();
        });

        paymentThread.start();
    }

    public synchronized Payment saveByNumberOfLeasingContractAndNumberOfPaymentInOtherThread (
            Integer numberOfLeasingContract, Integer numberOfPayment, BigDecimal sumOfMoney) {
        checkIfAllGetFileThreadsAreNotAlive();
        if (availableWriteInFile) {
            System.out.println("Ещё не окончена запись в файл");
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        //Читаем и преобразуем контракты
        List<LeasingContract> leasingContractList;
        try {
            leasingContractList =
                    objectMapper.readValue(fileLeasingContract, new TypeReference<List<LeasingContract>>(){});
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
        final BigDecimal sumOfMoneyRounded = sumOfMoney.setScale(2, RoundingMode.HALF_EVEN);
        leasingContractList
                .forEach(lc -> {
                    if (lc.getNumber().equals(numberOfLeasingContract)) {
                        lc.getPaymentList()
                                .forEach(p -> {
                                    if (p.getNumber().equals(numberOfPayment)) {
                                        if (!p.getSum().equals(sumOfMoneyRounded)) {
                                            throw new RuntimeException("Неверная сумма");
                                        }
                                        p.setPaymentStatus(PaymentStatus.PAID);
                                    }
                                });
                        boolean isAllElementsPaid = lc.getPaymentList().stream()
                                .allMatch(p -> p.getPaymentStatus().equals(PaymentStatus.PAID));
                        if (isAllElementsPaid) {
                            lc.setLeasingContractStatus(LeasingContractStatus.CLOSED);
                        }
                    }
                });
        //Читаем и преобразуем платежи
        List<Payment> paymentList;
        try {
            paymentList =
                    objectMapper.readValue(filePayment, new TypeReference<List<Payment>>(){});
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
        paymentList.forEach(p -> {
            if (p.getNumber().equals(numberOfPayment)) {
                p.setPaymentStatus(PaymentStatus.PAID);
            }
        });
        int numberPaymentFromDB;
        int numberLeasingContractFromDB;
        try {
            numberLeasingContractFromDB = objectMapper.readValue(fileLeasingContractSequence, new TypeReference<Integer>(){});
            numberPaymentFromDB = objectMapper.readValue(filePaymentSequence, new TypeReference<Integer>(){});
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }

        //Для последнего платежа меняем статус автомобиля на available
        Optional<Integer> maxNumberOfPayment = paymentList.stream()
                .filter(p -> p.getLeasingContractNumber().equals(numberOfLeasingContract))
                .map(p -> p.getNumber())
                .max(Comparator.naturalOrder());
        if (maxNumberOfPayment.isPresent()) {
            if (maxNumberOfPayment.get().equals(numberOfPayment)) {
                leasingContractList.forEach(lc -> {
                    if (lc.getNumber().equals(numberOfLeasingContract)) {
                        Car car = lc.getCar();
                        car.setCarStatus(CarStatus.AVAILABLE);
                        lc.setCar(car);
                        WriteInFileChangeCarStatusThread writeInFileChangeCarStatusThread =
                                new WriteInFileChangeCarStatusThread(this, car.getVin(), CarStatus.AVAILABLE);
                        writeInFileChangeCarStatusThread.start();
                    }
                });
            }
        }

        //Пишем контракты и платежи в файл
        availableWriteInFile = true;
        leasingContractSequenceWhenWriteInFile = numberLeasingContractFromDB;
        paymentSequenceWhenWriteInFile = numberPaymentFromDB;
        leasingContractListWhenWriteInFile = leasingContractList;
        paymentListWhenWriteInFile = paymentList;
        writeInFileType = WriteInFileType.LEASING_CONTRACT_LIST_AND_PAYMENT_LIST;
        notifyAll();

        return paymentList.stream()
                .filter(p -> p.getNumber().equals(numberOfPayment))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Payment> findAllByNumberOfLeasingContractPayment(Integer numberOfLeasingContract) {
        checkIfAllGetFileThreadsAreNotAlive();
        List<Payment> paymentList;
        try {
            paymentList =
                    objectMapper.readValue(filePayment, new TypeReference<List<Payment>>(){});
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
        return paymentList.stream()
                .filter(c -> c.getLeasingContractNumber().equals(numberOfLeasingContract))
                .sorted(Comparator.comparing(Payment::getNumber))
                .collect(Collectors.toList());
    }

    @Override
    public Payment getCurrentPaymentByLeasingContractNumber(Integer numberOfLeasingContract) {
        checkIfAllGetFileThreadsAreNotAlive();
        List<Payment> paymentList;
        try {
            paymentList = objectMapper.readValue(filePayment, new TypeReference<List<Payment>>(){});
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
        Optional<Payment> payment = paymentList.stream()
                .filter(p -> p.getLeasingContractNumber().equals(numberOfLeasingContract))
                .filter(p -> p.getPaymentStatus().equals(PaymentStatus.NOT_PAID))
                .sorted(Comparator.comparing(Payment::getNumber))
                .findFirst();
        return payment.orElse(null);
    }

    @Override
    public Integer findOrderOfNotPaidPaymentByClientNumber(Integer numberOfLeasingContract) {
        checkIfAllGetFileThreadsAreNotAlive();
        List<Payment> paymentList;
        try {
            paymentList = objectMapper.readValue(filePayment, new TypeReference<List<Payment>>(){});
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
        Integer result = (int) paymentList.stream()
                .filter(p -> p.getLeasingContractNumber().equals(numberOfLeasingContract))
                .filter(p -> p.getPaymentStatus().equals(PaymentStatus.PAID))
                .count();
        Integer sizeOflist = (int) paymentList.stream()
                .filter(p -> p.getLeasingContractNumber().equals(numberOfLeasingContract))
                .count();
        return ((result == sizeOflist) ? null : (result + 1));
    }

    private void checkIfAllGetFileThreadsAreNotAlive() {
        if (
                getFileThreadCar.isAlive() ||
                getFileThreadClient.isAlive() ||
                getFileThreadLeasingContract.isAlive() ||
                getFileThreadPayment.isAlive() ||
                getFileThreadClientSequence.isAlive() ||
                getFileThreadLeasingContractSequence.isAlive() ||
                getFileThreadPaymentSequence.isAlive()
        ) {
            throw new RuntimeException("Данные еще загружаются, пожалуйста, подождите...");
        }
        if (fileCar == null) {
            fileCar = getFileThreadCar.getFile();
        }
        if (fileClient == null) {
            fileClient = getFileThreadClient.getFile();
        }
        if (fileLeasingContract == null) {
            fileLeasingContract = getFileThreadLeasingContract.getFile();
        }
        if (filePayment == null) {
            filePayment = getFileThreadPayment.getFile();
        }
        if (fileClientSequence == null) {
            fileClientSequence = getFileThreadClientSequence.getFile();
        }
        if (fileLeasingContractSequence == null) {
            fileLeasingContractSequence = getFileThreadLeasingContractSequence.getFile();
        }
        if (filePaymentSequence == null) {
            filePaymentSequence = getFileThreadPaymentSequence.getFile();
        }
    }

    public synchronized void writeInFile() {
        while (!availableWriteInFile) {
            try {
                //System.out.println("Фоновый поток для записи файлов готов к работе");
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        //System.out.println("Фоновый поток для записи файлов занят");
        try {
            switch (writeInFileType) {
                case CAR_LIST:
                    objectMapper.writeValue(fileCar, carListWhenWriteInFile);
                    break;
                case CLIENT_LIST:
                    objectMapper.writeValue(fileClientSequence, clientSequenceWhenWriteInFile);
                    objectMapper.writeValue(fileClient, clientListWhenWriteInFile);
                    break;
                case LEASING_CONTRACT_LIST_AND_PAYMENT_LIST:
                    objectMapper.writeValue(fileLeasingContractSequence, leasingContractSequenceWhenWriteInFile);
                    objectMapper.writeValue(filePaymentSequence, paymentSequenceWhenWriteInFile);
                    objectMapper.writeValue(filePayment, paymentListWhenWriteInFile);
                    objectMapper.writeValue(fileLeasingContract, leasingContractListWhenWriteInFile);
                    break;
                default:
                    break;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        availableWriteInFile = false;
        notifyAll();
    }
     */
}
