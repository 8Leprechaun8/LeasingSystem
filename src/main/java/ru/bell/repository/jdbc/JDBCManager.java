package ru.bell.repository.jdbc;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.bell.dto.CarCriteria;
import ru.bell.dto.ClientCriteria;
import ru.bell.entity.*;
import ru.bell.exception.CarNotFoundException;
import ru.bell.exception.ClientNotFoundException;
import ru.bell.exception.IncorrectPaymentSumException;
import ru.bell.exception.LeasingContractFoundException;
import ru.bell.repository.CarRepository;
import ru.bell.repository.ClientRepository;
import ru.bell.repository.LeasingContractRepository;
import ru.bell.repository.PaymentRepository;
import ru.bell.repository.jdbc.thread.FileAndDBInitThread;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

//@Component("jdbcManager")
@Deprecated
public class JDBCManager /*implements CarRepository, ClientRepository, LeasingContractRepository, PaymentRepository*/ {

    /*
    private static final Logger logger = LoggerFactory.getLogger(JDBCManager.class);


    private static final String FILE_LEASING_CONTRACT_TITLE = "leasing_contract.txt";
    private static final String FILE_LEASING_CONTRACT_SEQUENCE_TITLE = "leasing_contract_sequence.txt";

    private static final String DB_URL = "jdbc:postgresql://localhost:5432/";
    private static final String ADMIN_USER = "postgres";
    private static final String ADMIN_PASSWORD = "postgres";
    private static final String DB_NAME = "postgres_bell";

    private File fileLeasingContract;
    private File fileLeasingContractSequence;

    private ObjectMapper objectMapper;

    private FileAndDBInitThread fileAndDBInitThread;

    @Autowired
    public JDBCManager(ObjectMapper objectMapper) {
        fileAndDBInitThread = new FileAndDBInitThread(this);
        fileAndDBInitThread.start();

        this.objectMapper = objectMapper;
    }

    @Override
    public Car saveCar(Car car) {
        checkIfFileAndDBInitThreadIsNotAlive();
        String sql = "INSERT INTO cars (vin, brand, model, year, price, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // Устанавливаем параметры
            pstmt.setString(1, car.getVin());
            pstmt.setString(2, car.getBrand());
            pstmt.setString(3, car.getModel());
            pstmt.setInt(4, car.getYear());
            pstmt.setBigDecimal(5, car.getPrice());
            pstmt.setString(6, car.getCarStatus().toString());
            // Выполняем запрос
            int rows = pstmt.executeUpdate();
            logger.info("Добавлено строк: " + rows);
        } catch (SQLException e) {
            logger.error("Ошибка: ", e);
        }
        return car;
    }

    @Override
    public List<Car> findAllCar() {
        checkIfFileAndDBInitThreadIsNotAlive();
        List<Car> carList = new ArrayList<>();
        String sql = "SELECT * FROM cars";
        try (Connection connection = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                Car car = new Car();
                car.setVin(resultSet.getString("vin"));
                car.setBrand(resultSet.getString("brand"));
                car.setModel(resultSet.getString("model"));
                car.setYear(resultSet.getInt("year"));
                car.setPrice(resultSet.getBigDecimal("price"));
                car.setCarStatus(convertStringToStatusCar(resultSet.getString("status")));
                carList.add(car);
            }
        } catch (SQLException e) {
            logger.error("Ошибка: ", e);
        }
        return carList;
    }

    @Override
    public List<Car> findAllByCarStatus(CarStatus carStatus) {
        checkIfFileAndDBInitThreadIsNotAlive();
        List<Car> carList = new ArrayList<>();
        String sql = "SELECT * FROM cars WHERE status = '" + carStatus.toString() + "'";
        try (Connection connection = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                Car car = new Car();
                car.setVin(resultSet.getString("vin"));
                car.setBrand(resultSet.getString("brand"));
                car.setModel(resultSet.getString("model"));
                car.setYear(resultSet.getInt("year"));
                car.setPrice(resultSet.getBigDecimal("price"));
                car.setCarStatus(convertStringToStatusCar(resultSet.getString("status")));
                carList.add(car);
            }
        } catch (SQLException e) {
            logger.error("Ошибка: ", e);
        }
        return carList;
    }

    @Override
    public List<Car> findAllByCriteriaCar(CarCriteria carCriteria) {
        checkIfFileAndDBInitThreadIsNotAlive();
        List<Car> carList = new ArrayList<>();
        String sql = "SELECT * FROM cars";
        int k = 0;
        if (carCriteria.getVin() != null && !carCriteria.getVin().isBlank()) {
            sql = sql + " WHERE vin = ?";
            ++k;
        }
        if (carCriteria.getBrand() != null && !carCriteria.getBrand().isBlank()) {
            if (k == 0) {
                sql = sql + " WHERE brand = ?";
            } else {
                sql = sql + " AND brand = ?";
            }
            ++k;
        }
        if (carCriteria.getModel() != null && !carCriteria.getModel().isBlank()) {
            if (k == 0) {
                sql = sql + " WHERE model = ?";
            } else {
                sql = sql + " AND model = ?";
            }
            ++k;
        }
        if (carCriteria.getYear() != null && carCriteria.getYear() != 0) {
            if (k == 0) {
                sql = sql + " WHERE year = ?";
            } else {
                sql = sql + " AND year = ?";
            }
            ++k;
        }
        try (Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            // Устанавливаем параметры
            k = 0;
            if (carCriteria.getVin() != null && !carCriteria.getVin().isBlank()) {
                pstmt.setString(++k, carCriteria.getVin());
            }
            if (carCriteria.getBrand() != null && !carCriteria.getBrand().isBlank()) {
                pstmt.setString(++k, carCriteria.getBrand());
            }
            if (carCriteria.getModel() != null && !carCriteria.getModel().isBlank()) {
                pstmt.setString(++k, carCriteria.getModel());
            }
            if (carCriteria.getYear() != null && carCriteria.getYear() != 0) {
                pstmt.setInt(++k, carCriteria.getYear());
            }
            // Выполняем запрос
            try (ResultSet resultSet = pstmt.executeQuery()) {
                while (resultSet.next()) {
                    Car car = new Car();
                    car.setVin(resultSet.getString("vin"));
                    car.setBrand(resultSet.getString("brand"));
                    car.setModel(resultSet.getString("model"));
                    car.setYear(resultSet.getInt("year"));
                    car.setPrice(resultSet.getBigDecimal("price"));
                    car.setCarStatus(convertStringToStatusCar(resultSet.getString("status")));
                    carList.add(car);
                }
            } catch (SQLException exception) {
                logger.error("Ошибка: ", exception);
            }
        } catch (SQLException ex) {
            logger.error("Ошибка: ", ex);
        }
        return carList;
    }

    @Override
    public void changeCarStatus(String VIN, CarStatus newStatus) {
        checkIfFileAndDBInitThreadIsNotAlive();
        String sql = "UPDATE cars SET status = ? WHERE vin = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // Устанавливаем параметры
            pstmt.setString(1, newStatus.toString());
            pstmt.setString(2, VIN);
            // Выполняем запрос
            int rows = pstmt.executeUpdate();
            logger.info("Изменено строк: " + rows);
        } catch (SQLException e) {
            logger.error("Ошибка: ", e);
        }
    }

    @Override
    public void deleteCar(CarCriteria carCriteria) {
        checkIfFileAndDBInitThreadIsNotAlive();
        String sql = "DELETE FROM cars WHERE status = 'AVAILABLE'";
        if (carCriteria.getVin() != null && !carCriteria.getVin().isBlank()) {
            sql = sql + " AND VIN = ?";
        }
        if (carCriteria.getBrand() != null && !carCriteria.getBrand().isBlank()) {
            sql = sql + " AND brand = ?";
        }
        if (carCriteria.getModel() != null && !carCriteria.getModel().isBlank()) {
            sql = sql + " AND model = ?";
        }
        if (carCriteria.getYear() != null && carCriteria.getYear() != 0) {
            sql = sql + " AND year = ?";
        }
        try (Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // Устанавливаем параметры
            int k = 0;
            if (carCriteria.getVin() != null && !carCriteria.getVin().isBlank()) {
                pstmt.setString(++k, carCriteria.getVin());
            }
            if (carCriteria.getBrand() != null && !carCriteria.getBrand().isBlank()) {
                pstmt.setString(++k, carCriteria.getBrand());
            }
            if (carCriteria.getModel() != null && !carCriteria.getModel().isBlank()) {
                pstmt.setString(++k, carCriteria.getModel());
            }
            if (carCriteria.getYear() != null && carCriteria.getYear() != 0) {
                pstmt.setInt(++k, carCriteria.getYear());
            }
            int rows = pstmt.executeUpdate();
            logger.info("Удалено строк: " + rows);
        } catch (SQLException e) {
            logger.error("Ошибка: ", e);
        }
    }

    @Override
    public Client saveClient(Client client) {
        checkIfFileAndDBInitThreadIsNotAlive();
        Client savedClient = client;
        String sql = "INSERT INTO clients (fio, passport, phone) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, client.getFio());
            pstmt.setString(2, client.getPassport());
            pstmt.setString(3, client.getPhone());
            int rows = pstmt.executeUpdate();
            logger.info("Добавлено строк: " + rows);
        } catch (SQLException e) {
            logger.error("Ошибка: ", e);
        }
        String sqlRead = "SELECT * FROM clients WHERE id IN (SELECT max(id) AS id FROM clients)";
        try (Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD);
             Statement statement = conn.createStatement();
             ResultSet resultSet = statement.executeQuery(sqlRead)) {
            while (resultSet.next()) {
                savedClient.setId(resultSet.getInt("id"));
                savedClient.setFio(resultSet.getString("fio"));
                savedClient.setPassport(resultSet.getString("passport"));
                savedClient.setPhone(resultSet.getString("phone"));
            }
        } catch (SQLException e) {
            logger.error("Ошибка: ", e);
        }
        return savedClient;
    }

    @Override
    public List<Client> findAllClient() {
        checkIfFileAndDBInitThreadIsNotAlive();
        List<Client> clientList = new ArrayList<>();
        String sql = "SELECT * FROM clients";
        try (Connection connection = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                Client client = new Client();
                client.setId(resultSet.getInt("id"));
                client.setFio(resultSet.getString("fio"));
                client.setPassport(resultSet.getString("passport"));
                client.setPhone(resultSet.getString("phone"));
                clientList.add(client);
            }
        } catch (SQLException e) {
            logger.error("Ошибка: ", e);
        }
        return clientList;
    }

    @Override
    public List<Client> findAllClientByCriteriaClient(ClientCriteria clientCriteria) {
        checkIfFileAndDBInitThreadIsNotAlive();
        List<Client> clientList = new ArrayList<>();
        String sql = "SELECT * FROM clients";
        int k = 0;
        if (clientCriteria.getFio() != null && !clientCriteria.getFio().isBlank()) {
            sql = sql + " WHERE fio = ?";
            ++k;
        }
        if (clientCriteria.getPassport() != null && !clientCriteria.getPassport().isBlank()) {
            if (k == 0) {
                sql = sql + " WHERE passport = ?";
            } else {
                sql = sql + " AND passport = ?";
            }
            ++k;
        }
        if (clientCriteria.getPhone() != null && !clientCriteria.getPhone().isBlank()) {
            if (k == 0) {
                sql = sql + " WHERE phone = ?";
            } else {
                sql = sql + " AND phone = ?";
            }
            ++k;
        }
        try (Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            // Устанавливаем параметры
            k = 0;
            if (clientCriteria.getFio() != null && !clientCriteria.getFio().isBlank()) {
                pstmt.setString(++k, clientCriteria.getFio());
            }
            if (clientCriteria.getPassport() != null && !clientCriteria.getPassport().isBlank()) {
                pstmt.setString(++k, clientCriteria.getPassport());
            }
            if (clientCriteria.getPhone() != null && !clientCriteria.getPhone().isBlank()) {
                pstmt.setString(++k, clientCriteria.getPhone());
            }
            // Выполняем запрос
            try (ResultSet resultSet = pstmt.executeQuery()) {
                while (resultSet.next()) {
                    Client client = new Client();
                    client.setId(resultSet.getInt("id"));
                    client.setFio(resultSet.getString("fio"));
                    client.setPassport(resultSet.getString("passport"));
                    client.setPhone(resultSet.getString("phone"));
                    clientList.add(client);
                }
            } catch (SQLException exception) {
                logger.error("Ошибка: ", exception);
            }
        } catch (SQLException ex) {
            logger.error("Ошибка: ", ex);
        }
        return clientList;
    }

    @Override
    public void deleteClient(ClientCriteria clientCriteria) {
        checkIfFileAndDBInitThreadIsNotAlive();
        String sql = "DELETE FROM clients";
        int k = 0;
        if (clientCriteria.getFio() != null && !clientCriteria.getFio().isBlank()) {
            sql = sql + " WHERE fio = ?";
            ++k;
        }
        if (clientCriteria.getPassport() != null && !clientCriteria.getPassport().isBlank()) {
            if (k == 0) {
                sql = sql + " WHERE passport = ?";
            } else {
                sql = sql + " AND passport = ?";
            }
            ++k;
        }
        if (clientCriteria.getPhone() != null && !clientCriteria.getPhone().isBlank()) {
            if (k == 0) {
                sql = sql + " WHERE phone = ?";
            } else {
                sql = sql + " AND phone = ?";
            }
            ++k;
        }
        try (Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // Устанавливаем параметры
            k = 0;
            if (clientCriteria.getFio() != null && !clientCriteria.getFio().isBlank()) {
                pstmt.setString(++k, clientCriteria.getFio());
            }
            if (clientCriteria.getPassport() != null && !clientCriteria.getPassport().isBlank()) {
                pstmt.setString(++k, clientCriteria.getPassport());
            }
            if (clientCriteria.getPhone() != null && !clientCriteria.getPhone().isBlank()) {
                pstmt.setString(++k, clientCriteria.getPhone());
            }
            int rows = pstmt.executeUpdate();
            logger.error("Удалено строк: " + rows);
        } catch (SQLException e) {
            logger.error("Ошибка: ", e);
        }
    }

    @Override
    public synchronized LeasingContract saveLeasingContract(LeasingContract leasingContract) throws
            LeasingContractFoundException,
            ClientNotFoundException,
            CarNotFoundException {
        checkIfFileAndDBInitThreadIsNotAlive();
        try (Connection connection = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)) {
            connection.setAutoCommit(false);
            try {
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
                    throw new LeasingContractFoundException("Данные уже имеются в файле, нельзя добавить новую запись");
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
                    Client clientFromDB = null;
                    String sqlClient = "SELECT * FROM clients WHERE id = ?";
                    try (PreparedStatement pstmt = connection.prepareStatement(sqlClient)) {
                        pstmt.setInt(1, leasingContract.getClient().getId());
                        // Выполняем запрос
                        try (ResultSet resultSet = pstmt.executeQuery()) {
                            while (resultSet.next()) {
                                Client client = new Client();
                                client.setId(resultSet.getInt("id"));
                                client.setFio(resultSet.getString("fio"));
                                client.setPassport(resultSet.getString("passport"));
                                client.setPhone(resultSet.getString("phone"));
                                clientFromDB = client;
                            }
                        } catch (SQLException exception) {
                            logger.error("Ошибка: ", exception);
                        }
                    } catch (SQLException ex) {
                        logger.error("Ошибка: ", ex);
                    }
                    if (clientFromDB != null) {
                        leasingContract.setClient(clientFromDB);
                    } else {
                        throw new ClientNotFoundException("Нет такого пользователя");
                    }
                    //Получение автомобиля
                    Car carFromDB = null;
                    String sqlCar = "SELECT * FROM cars WHERE vin = ?";
                    try (PreparedStatement pstmt = connection.prepareStatement(sqlCar)
                    ) {
                        pstmt.setString(1, leasingContract.getCar().getVin());
                        // Выполняем запрос
                        try (ResultSet resultSet = pstmt.executeQuery()) {
                            while (resultSet.next()) {
                                Car car = new Car();
                                car.setVin(resultSet.getString("vin"));
                                car.setBrand(resultSet.getString("brand"));
                                car.setModel(resultSet.getString("model"));
                                car.setYear(resultSet.getInt("year"));
                                car.setPrice(resultSet.getBigDecimal("price"));
                                car.setCarStatus(convertStringToStatusCar(resultSet.getString("status")));
                                carFromDB = car;
                            }
                        } catch (SQLException exception) {
                            logger.error("Ошибка: ", exception);
                        }
                    } catch (SQLException ex) {
                        logger.error("Ошибка: ", ex);
                    }
                    if (carFromDB != null) {
                        carFromDB.setCarStatus(CarStatus.IN_LEASING);
                        leasingContract.setCar(carFromDB);
                    } else {
                        throw new CarNotFoundException("Нет такого автомобиля");
                    }
                    //Заполнение платежей
                    List<Payment> paymentList = new ArrayList<>();
                    BigDecimal sumPerMonth = leasingContract.calculatePaymentPerMonth();
                    for (int i = 0; i < leasingContract.getPeriodInMonths(); ++i) {
                        Payment payment = new Payment(
                                (i + 1),
                                sumPerMonth,
                                PaymentStatus.NOT_PAID,
                                numberLeasingContract);
                        //Сохранить платеж
                        String sql = "INSERT INTO payments (number, sum, status, number_of_contract) VALUES (?, ?, ?, ?)";
                        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                            pstmt.setInt(1, payment.getNumber());
                            pstmt.setBigDecimal(2, payment.getSum());
                            pstmt.setString(3, payment.getPaymentStatus().toString());
                            pstmt.setInt(4, payment.getLeasingContractNumber());
                            int rows = pstmt.executeUpdate();
                            logger.info("Добавлено строк: " + rows);
                        } catch (SQLException e) {
                            logger.error("Ошибка: ", e);
                        }
                        paymentList.add(payment);
                    }
                    leasingContract.setPaymentList(paymentList);
                    leasingContractFromDBList.add(leasingContract);
                    //Сохранение котракта в бд. Сохранение счетчика в бд.
                    try {
                        objectMapper.writeValue(fileLeasingContractSequence, numberLeasingContract);
                        objectMapper.writeValue(fileLeasingContract, leasingContractFromDBList);
                    } catch (IOException e) {
                        logger.error("Ошибка: ", e);
                    }
                    //Изменить статус автомобиля
                    changeCarStatus(leasingContract.getCar().getVin(), CarStatus.IN_LEASING);
                }
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                logger.error("Ошибка: ", exception);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return leasingContract;
    }

    @Override
    public LeasingContract findByNumber(Integer number) {
        checkIfFileAndDBInitThreadIsNotAlive();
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
        checkIfFileAndDBInitThreadIsNotAlive();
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
        checkIfFileAndDBInitThreadIsNotAlive();
        List<LeasingContract> leasingContractList;
        try {
            leasingContractList =
                    objectMapper.readValue(fileLeasingContract, new TypeReference<List<LeasingContract>>(){});
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
        leasingContractList
                .forEach(lc -> {
                    if (lc.getNumber().equals(id)
                            && LeasingContractStatus.ACTIVE.equals(lc.getLeasingContractStatus())) {
                        lc.setLeasingContractStatus(LeasingContractStatus.CLOSED);
                        Car car = lc.getCar();
                        car.setCarStatus(CarStatus.AVAILABLE);
                        lc.setCar(car);
                        changeCarStatus(car.getVin(), CarStatus.AVAILABLE);
                    }
                });
        //Пишем контракты в файл
        try {
            objectMapper.writeValue(fileLeasingContract, leasingContractList);
        } catch (IOException e) {
            logger.error("Ошибка: ", e);
        }
    }

    @Override
    public void saveByNumberOfLeasingContractAndNumberOfPayment(
            Integer numberOfLeasingContract, Integer numberOfPayment, BigDecimal sumOfMoney) throws
            IncorrectPaymentSumException {
        checkIfFileAndDBInitThreadIsNotAlive();
        try (Connection connection = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)) {
            connection.setAutoCommit(false);
            try {
                //Читаем и преобразуем контракты
                List<LeasingContract> leasingContractList;
                try {
                    leasingContractList =
                            objectMapper.readValue(fileLeasingContract, new TypeReference<List<LeasingContract>>(){});
                } catch (IOException exception) {
                    throw new RuntimeException(exception);
                }
                final BigDecimal sumOfMoneyRounded = sumOfMoney.setScale(2, RoundingMode.HALF_EVEN);
                try {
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
                } catch (RuntimeException exc) {
                    throw new IncorrectPaymentSumException(exc.getMessage());
                }
                //Преобразуем платежи
                String sql = "UPDATE payments SET status = ? WHERE number = ? AND number_of_contract = ?";
                try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                    // Устанавливаем параметры
                    pstmt.setString(1, PaymentStatus.PAID.toString());
                    pstmt.setInt(2, numberOfPayment);
                    pstmt.setInt(3, numberOfLeasingContract);
                    // Выполняем запрос
                    int rows = pstmt.executeUpdate();
                    logger.info("Изменено строк: " + rows);
                } catch (SQLException e) {
                    logger.error("Ошибка: ", e);
                }
                int numberLeasingContractFromDB;
                try {
                    numberLeasingContractFromDB = objectMapper.readValue(fileLeasingContractSequence, new TypeReference<Integer>(){});
                } catch (IOException exception) {
                    throw new RuntimeException(exception);
                }
                //Для последнего платежа меняем статус автомобиля на available
                Integer maxNumberOfPayment = null;
                String sqlRead = "SELECT max(number) AS number FROM payments WHERE number_of_contract = ?";
                try (PreparedStatement pstmt = connection.prepareStatement(sqlRead)) {
                    pstmt.setInt(1, numberOfLeasingContract);
                    try (ResultSet resultSet = pstmt.executeQuery()) {
                        while (resultSet.next()) {
                            maxNumberOfPayment = resultSet.getInt("number");
                        }
                    } catch (SQLException exception) {
                        logger.error("Ошибка: ", exception);
                    }
                } catch (SQLException e) {
                    logger.error("Ошибка: ", e);
                }
                if (maxNumberOfPayment != null) {
                    if (maxNumberOfPayment.equals(numberOfPayment)) {
                        leasingContractList.forEach(lc -> {
                            if (lc.getNumber().equals(numberOfLeasingContract)) {
                                Car car = lc.getCar();
                                car.setCarStatus(CarStatus.AVAILABLE);
                                lc.setCar(car);
                                changeCarStatus(car.getVin(), CarStatus.AVAILABLE);
                            }
                        });
                    }
                } else {
                    throw new RuntimeException("Ошибка при смене статуса автомобиля");
                }
                //Пишем контракты в файл
                try {
                    objectMapper.writeValue(fileLeasingContractSequence, numberLeasingContractFromDB);
                    objectMapper.writeValue(fileLeasingContract, leasingContractList);
                } catch (IOException e) {
                    logger.error("Ошибка: ", e);
                }
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback(); // Откатываем при ошибке
                logger.error("Ошибка: ", exception);
            }
        } catch (SQLException e) {
            logger.error("Ошибка: ", e);
        }
    }

    @Override
    public List<Payment> findAllByNumberOfLeasingContractPayment(Integer numberOfLeasingContract) {
        checkIfFileAndDBInitThreadIsNotAlive();
        List<Payment> paymentList = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE number_of_contract = ? ORDER BY number ASC";
        try (Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, numberOfLeasingContract);
            try (ResultSet resultSet = pstmt.executeQuery()) {
                while (resultSet.next()) {
                    Payment payment = new Payment();
                    payment.setNumber(resultSet.getInt("number"));
                    payment.setSum(resultSet.getBigDecimal("sum"));
                    payment.setPaymentStatus(convertStringToStatusPayment(resultSet.getString("status")));
                    payment.setLeasingContractNumber(resultSet.getInt("number_of_contract"));
                    paymentList.add(payment);
                }
            } catch (SQLException exception) {
                logger.error("Ошибка: ", exception);
            }
        } catch (SQLException ex) {
            logger.error("Ошибка: ", ex);
        }
        return paymentList;
    }

    @Override
    public Payment getCurrentPaymentByLeasingContractNumber(Integer numberOfLeasingContract) {
        checkIfFileAndDBInitThreadIsNotAlive();
        Payment payment = null;
        String sql = "SELECT * FROM payments WHERE number IN (SELECT min(number) FROM payments WHERE number_of_contract = ? AND status = 'NOT_PAID')";
        try (Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, numberOfLeasingContract);
            try (ResultSet resultSet = pstmt.executeQuery()) {
                while (resultSet.next()) {
                    payment = new Payment();
                    payment.setNumber(resultSet.getInt("number"));
                    payment.setSum(resultSet.getBigDecimal("sum"));
                    payment.setPaymentStatus(convertStringToStatusPayment(resultSet.getString("status")));
                    payment.setLeasingContractNumber(resultSet.getInt("number_of_contract"));
                }
            } catch (SQLException exception) {
                logger.error("Ошибка: ", exception);
            }
        } catch (SQLException ex) {
            logger.error("Ошибка: ", ex);
        }
        return payment;
    }

    @Override
    public Integer findOrderOfNotPaidPaymentByClientNumber(Integer numberOfLeasingContract) {
        checkIfFileAndDBInitThreadIsNotAlive();
        Integer countForPaid = null;
        Integer countForAll = null;
        try (Connection connection = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)) {
            connection.setAutoCommit(false);
            try {
                String sql = "SELECT count(*) AS count FROM payments WHERE number_of_contract = ? AND status = 'PAID'";
                try (PreparedStatement pstmt = connection.prepareStatement(sql)
                ) {
                    pstmt.setInt(1, numberOfLeasingContract);
                    try (ResultSet resultSet = pstmt.executeQuery()) {
                        while (resultSet.next()) {
                            countForPaid = resultSet.getInt("count");
                        }
                    } catch (SQLException exception) {
                        logger.error("Ошибка: ", exception);
                    }
                } catch (SQLException ex) {
                    logger.error("Ошибка: ", ex);
                }
                String sqlForAll = "SELECT count(*) AS count FROM payments WHERE number_of_contract = ?";
                try (PreparedStatement pstmt = connection.prepareStatement(sqlForAll)
                ) {
                    pstmt.setInt(1, numberOfLeasingContract);
                    try (ResultSet resultSet = pstmt.executeQuery()) {
                        while (resultSet.next()) {
                            countForAll = resultSet.getInt("count");
                        }
                    } catch (SQLException exception) {
                        logger.error("Ошибка: ", exception);
                    }
                } catch (SQLException ex) {
                    logger.error("Ошибка: ", ex);
                }
                if (countForPaid == null || countForAll == null) {
                    throw new RuntimeException("Ошибка");
                }
                connection.commit();
            } catch (Exception e) {
                connection.rollback();
                logger.error("Ошибка: ", e);
            }
        } catch (SQLException ex) {
            logger.error("Ошибка: ", ex);
        }
        return (countForPaid.equals(countForAll) ? null : (countForPaid + 1));
    }

    public void createDB() {
        //Создание базы данных
        try (
                Connection conn = DriverManager.getConnection(DB_URL + "postgres", ADMIN_USER, ADMIN_PASSWORD);
                Statement stmt = conn.createStatement()
        ) {
            String ifDataBaseExists = "SELECT EXISTS(SELECT 1 FROM pg_database WHERE datname = '"+ DB_NAME +"')";
            ResultSet resultSet = stmt.executeQuery(ifDataBaseExists);
            Boolean ifDataBaseExistsFlag = false;
            while (resultSet.next()) {
                ifDataBaseExistsFlag = resultSet.getBoolean(1);
            }
            if (!ifDataBaseExistsFlag) {
                String sql = "CREATE DATABASE " + DB_NAME +
                        " WITH ENCODING = 'UTF8'" +
                        " OWNER = " + ADMIN_USER +
                        " TEMPLATE = template0" +
                        " LC_COLLATE = 'en_US.UTF-8'" +
                        " LC_CTYPE = 'en_US.UTF-8'" +
                        " CONNECTION LIMIT = -1;";
                stmt.executeUpdate(sql);
                logger.info("База данных '" + DB_NAME + "' успешно создана.");
            } else {
                logger.info("База данных '" + DB_NAME + "' уже существует.");
            }
        } catch (SQLException e) {
            logger.error("Ошибка при создании базы данных:");
            logger.error("Ошибка: ", e);
        }
        //Создание таблиц в базе данных
        try (
                Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD);
                Statement stmt = conn.createStatement()
        ) {
            String createTableCars = "CREATE TABLE IF NOT EXISTS cars (" +
                    "vin VARCHAR(17) PRIMARY KEY, " +
                    "brand VARCHAR(100) NOT NULL, " +
                    "model VARCHAR(100) NOT NULL, " +
                    "year INTEGER NOT NULL, " +
                    "price DECIMAL(10,2) NOT NULL, " +
                    "status VARCHAR(100) NOT NULL" +
                    ")";
            stmt.execute(createTableCars);
            logger.info("Таблица 'cars' успешно создана.");
        } catch (SQLException e) {
            logger.error("Ошибка при создании таблицы 'cars':");
            logger.error("Ошибка: ", e);
        }
        try (
                Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD);
                Statement stmt = conn.createStatement()
        ) {
            String createTableClients = "CREATE TABLE IF NOT EXISTS clients (" +
                    "id SERIAL PRIMARY KEY, " +
                    "fio VARCHAR(100) NOT NULL, " +
                    "passport VARCHAR(11) NOT NULL, " +
                    "phone VARCHAR(12) NOT NULL" +
                    ")";
            stmt.execute(createTableClients);
            logger.info("Таблица 'clients' успешно создана.");
        } catch (SQLException e) {
            logger.error("Ошибка при создании таблицы 'clients':");
            logger.error("Ошибка: ", e);
        }
        try (
                Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD);
                Statement stmt = conn.createStatement()
        ) {
            String createTablePayments = "CREATE TABLE IF NOT EXISTS payments (" +
                    "number INTEGER NOT NULL, " +
                    "sum DECIMAL(10,2) NOT NULL, " +
                    "status VARCHAR(100) NOT NULL, " +
                    "number_of_contract INTEGER NOT NULL, " +
                    "PRIMARY KEY (number, number_of_contract)" +
                    ")";
            stmt.execute(createTablePayments);
            logger.info("Таблица 'payments' успешно создана.");
        } catch (SQLException e) {
            logger.error("Ошибка при создании таблицы 'payments':");
            logger.error("Ошибка: ", e);
        }
        //Создание файлов
        fileLeasingContract = getFile(fileLeasingContract, FILE_LEASING_CONTRACT_TITLE);
        fileLeasingContractSequence = getFile(fileLeasingContractSequence, FILE_LEASING_CONTRACT_SEQUENCE_TITLE);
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
                        if (FILE_LEASING_CONTRACT_SEQUENCE_TITLE.equals(title)) {
                            bufferedWriter.write("0");
                        } else {
                            bufferedWriter.write("[]");
                        }
                        bufferedWriter.close();
                    } catch (IOException ex) {
                        logger.error("Неудачная запись в файл " + title);
                        logger.error("Ошибка: ", ex);
                    }
                } else {
                    logger.info("Файл " + title + " уже существует");
                }
            } catch (IOException exception) {
                logger.error("Ошибка: ", exception);
            }
            return file;
        } else {
            return file;
        }
    }

    private void checkIfFileAndDBInitThreadIsNotAlive() {
        if (fileAndDBInitThread.isAlive()) {
            throw new RuntimeException("Данные еще загружаются, пожалуйста, подождите...");
        }
    }

    private CarStatus convertStringToStatusCar(String status) {
        switch (status) {
            case "AVAILABLE":
                return CarStatus.AVAILABLE;
            case "IN_LEASING":
                return CarStatus.IN_LEASING;
            default:
                return CarStatus.AVAILABLE;
        }
    }

    private PaymentStatus convertStringToStatusPayment(String status) {
        switch (status) {
            case "PAID":
                return PaymentStatus.PAID;
            case "NOT_PAID":
                return PaymentStatus.NOT_PAID;
            default:
                return PaymentStatus.NOT_PAID;
        }
    }
     */
}
