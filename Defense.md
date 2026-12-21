# ЛР №4 — подготовка к защите

**Главное о своей работе:** Spring MVC без Boot, Thymeleaf, WAR на WildFly, общая история в singleton-бине. БД не требовалась. Ниже JPA и Spring Boot — теория, а не технологии, которые якобы используются в проекте.

## Как работает моя программа

1. WildFly обнаруживает Spring initializer; `WebInitializer` создаёт DispatcherServlet и его контекст с `WebConfig`. `@EnableWebMvc` включает инфраструктуру MVC, `@ComponentScan` находит контроллер и бин.
2. Браузер отправляет POST /points. DispatcherServlet через HandlerMapping выбирает метод `LabController.check`, через HandlerAdapter вызывает его и связывает параметры с MultiValueMap.
3. `PointInput.read` проверяет наличие ровно одного X, Y, R, формат и диапазоны. AreaChecker сравнивает координаты с тремя фигурами. При ошибке HTTP 400, история не меняется.
4. `HistoryBean.add` сохраняет результат. Flash-атрибут передаёт последнюю проверку следующему GET /points. Redirect защищает от дублирования POST при F5.
5. Controller кладёт список в Model. ThymeleafViewResolver находит шаблон, движок заменяет `th:text`, `th:each` и прочие атрибуты на HTML.
6. Клик по Canvas пересчитывает пиксели в X/Y с отрицательным направлением Y, отправляет fetch POST /points/graph. Сервер возвращает фрагмент `points :: history`; JS заменяет таблицу и рисует точки текущего R. Без R показывает ошибку.
7. GET / показывает snapshot истории (всего, попадания, промахи, дата). POST /clear очищает общую историю. Подтверждение — HTML dialog, не alert/confirm/prompt.

**Геометрия:** треугольник: -R/2 ≤ x ≤ 0 и 0 ≤ y ≤ x + R/2; круг: x,y ≥ 0 и x²+y² ≤ (R/2)²; прямоугольник: 0 ≤ x ≤ R и -R/2 ≤ y ≤ 0. Результат — OR. BigDecimal сравнивает десятичные значения точно, compareTo не учитывает разницу масштабов (1.0 и 1.00 равны). Сервер не доверяет JS.

**Почему не session?** Статистика и очистка по условию общие; singleton Spring один на ApplicationContext. В отличие от ЛР №3 listener не нужен. ReentrantLock защищает список и дату, а snapshot отдаёт неизменяемую копию; иначе очистка между подсчётом попаданий и общего числа может дать неверную статистику. Данные не переживают рестарт.

## 22 вопроса к защите

### 1. Принцип шаблонизации. FreeMarker и Thymeleaf
Сервер объединяет шаблон и модель данных, выдаёт HTML. FreeMarker использует директивы вроде `<#list>` и `${...}`. Thymeleaf работает с HTML-атрибутами `th:each`, `th:text`, `th:if`, поэтому шаблон остаётся читаемым HTML. У нас два шаблона и фрагмент истории.

### 2. ORM и Hibernate ORM
ORM отображает классы и объекты на таблицы и строки БД, связи объектов — на внешние ключи/таблицы связей. Hibernate — реализация JPA и ORM: генерирует SQL, отслеживает изменения managed-сущностей, поддерживает запросы и кеширование.

### 3. JPA, базовые аннотации, JPQL
Jakarta Persistence (JPA) — спецификация ORM. `@Entity` — сущность, `@Id` — ключ, `@GeneratedValue` — генерация ключа, `@Table`, `@Column` — отображение, `@OneToMany`, `@ManyToOne` — связи. JPQL оперирует сущностями/полями: `SELECT p FROM Point p WHERE p.hit = true`, а не именами таблиц.

### 4. Взаимодействие компонентов типового ORM-приложения
Controller → service (транзакция) → repository/DAO → EntityManager → Hibernate → JDBC → БД. EntityManager управляет persistence context, ORM преобразует запросы и записи. Сервис возвращает данные контроллеру. У нас вместо ORM — HistoryBean в памяти.

### 5. EntityManager
`persist` делает новую сущность managed; `find` ищет по PK; `merge` возвращает managed-копию состояния; `remove` помечает managed-объект на удаление; `flush` синхронизирует изменения с БД (не обязательно commit). Application-managed создают через EntityManagerFactory и сами закрывают; container-managed внедряют через `@PersistenceContext`, жизненным циклом управляет контейнер.

### 6. Spring Framework и Jakarta EE
Jakarta EE — набор стандартов (Servlet, CDI, JPA и т. д.), реализуемых серверами вроде WildFly. Spring — фреймворк с собственным DI/IoC, MVC, транзакциями и интеграциями. Spring может работать поверх Jakarta Servlet API, как в этой работе; не является сервером приложений.

### 7. ApplicationContext
Контейнер Spring: создаёт, конфигурирует и связывает бины, управляет жизненным циклом; также ресурсы, события, Environment и i18n. У нас создаётся при регистрации DispatcherServlet, содержит WebConfig, LabController, HistoryBean и MVC-инфраструктуру.

### 8. Области видимости бинов
singleton (по умолчанию) — один экземпляр на определение бина в контексте; prototype — новый при каждом запросе к контейнеру; request — на HTTP-запрос; session — на HTTP-сессию; application — на ServletContext; websocket — на WebSocket-сессию. Singleton не означает потокобезопасность.

### 9. CDI и IoC
IoC — управление созданием и связями объектов передаётся контейнеру; DI — способ IoC, внедрение зависимостей. CDI (Contexts and Dependency Injection) — стандарт Jakarta EE для DI и контекстов. Spring использует собственное внедрение, например конструктор LabController получает HistoryBean.

### 10. Поиск бинов, @Qualifier и @Primary
При внедрении Spring ищет подходящие бины по типу. При нескольких кандидатах `@Primary` задаёт предпочтительный бин, `@Qualifier("name")` уточняет нужный кандидат; имя поля/параметра может помочь при разрешении неоднозначности. У нас HistoryBean один, отдельная аннотация Autowired для единственного конструктора не нужна.

### 11. Environment
Доступ к свойствам конфигурации и профилям: `getProperty("key")`, `getActiveProfiles()`. Источники — системные свойства, переменные окружения и дополнительные PropertySource; профили выбирают конфигурацию. Отличается от Model, который несёт данные конкретного HTTP-ответа.

### 12. PostConstruct и трёхфазный конструктор
Условно: создание объекта (конструктор) → внедрение зависимостей → инициализация (`@PostConstruct`, init-методы). PostConstruct вызывается после DI, когда зависимости доступны; перед уничтожением управляемого бина возможен `@PreDestroy`. В ЛР этот метод не нужен.

### 13. Сканирование и конфигурация
`@Configuration` объявляет класс конфигурации; `@Bean` регистрирует объект, возвращённый методом; `@ComponentScan` ищет классы с `@Component`, `@Controller`, `@Service`, `@Repository` и регистрирует их. WebConfig сканирует ru.itmo.web.lab4.

### 14. Общая архитектура Spring Web MVC
Servlet Front Controller принимает запрос, ищет обработчик, вызывает его, получает ModelAndView/имя view и модель, затем рендерит ответ. Модель — данные и бизнес-логика, view — отображение, controller — координация. REST-ответ может формироваться без view.

### 15. DispatcherServlet
Главный servlet Spring MVC (Front Controller). Управляет обработкой запросов, делегирует выбор и вызов обработчика, обработку исключений и рендеринг. В проекте зарегистрирован на "/" через WebInitializer.

### 16. HandlerMapping и HandlerAdapter
HandlerMapping определяет, какой обработчик подходит URL и HTTP-методу (например, RequestMappingHandlerMapping). HandlerAdapter умеет вызвать найденный обработчик, разрешить аргументы и обработать возвращаемое значение. Mapping отвечает «кто», Adapter — «как вызвать».

### 17. View и ViewResolver
ViewResolver превращает логическое имя представления в объект View. View рендерит модель в ответ. Наш ThymeleafViewResolver использует SpringTemplateEngine и шаблоны в WEB-INF/views с суффиксом .html. `points :: history` — рендеринг фрагмента.

### 18. Controller и Model
`@Controller` — Spring-бин с методами обработки запросов. `@GetMapping`, `@PostMapping` задают маршруты. Model — набор именованных атрибутов для шаблона. Контроллер передаёт results, stats, error и другие значения, а не формирует HTML вручную.

### 19. Конфигурация MVC без Spring Boot
Нужны зависимости spring-webmvc, Servlet API, конфигурация контекста и регистрация DispatcherServlet (web.xml либо Java initializer). В нашей работе WebInitializer возвращает WebConfig и mapping "/", WebConfig задаёт @EnableWebMvc, сканирование, view resolver и ресурсы.

### 20. Spring Boot
Надстройка над Spring, упрощает старт: автоконфигурация по classpath и свойствам, starter-зависимости совместимых версий, встроенный сервер, готовые инструменты запуска. Не заменяет Spring MVC; можно собрать WAR и для внешнего контейнера. У нас Boot не используется.

### 21. ConfigurationProperties
`@ConfigurationProperties(prefix="app")` в Boot связывает группу свойств с типизированным объектом, поддерживает вложенные свойства, валидацию и списки. В отличие от `@Value` удобно для группы настроек. Нужно зарегистрировать класс (например, через @ConfigurationPropertiesScan или @EnableConfigurationProperties).

### 22. Spring Data JPA
Упрощает слой репозиториев: интерфейс `JpaRepository<Entity, ID>` предоставляет CRUD, пагинацию, сортировку; методы типа findByHitTrue строят запрос по имени, @Query задаёт JPQL/SQL. Реализация создаётся Spring, под ней JPA/EntityManager и ORM-провайдер.

## Быстрые ответы на вопросы по коду

- **Что такое WAR?** Архив веб-приложения с WEB-INF/classes, WEB-INF/lib и ресурсами. Servlet API не включаем: его предоставляет WildFly (scope provided).
- **Почему POST?** Изменяет состояние (добавление/очистка). GET не должен добавлять или удалять точки. Redirect после POST инициирует новый GET.
- **Почему ReentrantLock?** Несколько HTTP-запросов могут одновременно использовать singleton. Lock гарантирует согласованное состояние; finally освобождает его при исключении.
- **Почему все точки не требуют X из списка?** При вводе с формы требуют. График — другой предусмотренный способ задания произвольной координаты, проверяем границы самого Canvas.
- **Где сервер считает попадание?** AreaChecker.isHit. JS рисует область и цвета по data-hit из серверного HTML, а не решает задачу повторно.
- **Что будет при очистке?** Список удаляется, дата записывается (МСК); на следующем GET и в статистике, и в истории нули. Открытая ранее вкладка обновится при новом запросе.
