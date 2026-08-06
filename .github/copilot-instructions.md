# ☕ Bonnes Pratiques Java & Spring Boot

Guide de développement pour assurer la qualité et la cohérence du code.

---

## 💻 Standards de Développement

### Naming & Conventions

```java
// ✅ Noms explicites et clairs
public class EventService { }
public interface EventRepository { }
public class EventController { }
public record CreateEventRequest(String title, LocalDateTime startDate) { }
public class EventResponse { }
public class EventNotFoundException extends RuntimeException { }

// ❌ À éviter
public class ES { }
public class EventUtil { }
public class EventHelp { }
```

### Utilisation des Annotations

```java
// ✅ Lombok - Réduit le boilerplate
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Event {
    private String id;
    private String title;
}

// ✅ Logging avec @Slf4j
@Slf4j
@Service
public class EventService {
    public void process() {
        log.info("Processing event");
    }
}

// ❌ Éviter d'instancier Logger manuellement
// private static final Logger logger = LoggerFactory.getLogger(EventService.class);
```

### Dependency Injection

```java
// ✅ Injection via constructeur (recommandée)
@Service
@RequiredArgsConstructor
public class EventService {
    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
}

// ✅ Alternative avec @Autowired (moins préféré)
@Service
public class EventService {
    @Autowired
    private EventRepository eventRepository;
}

// ❌ À éviter - injection manuelle
EventService service = new EventService();
service.setRepository(repo); // Service Locator anti-pattern
```

### Gestion des Transactions

```java
// ✅ Transactional au niveau service
@Service
@Transactional
@RequiredArgsConstructor
public class EventService {
    private final EventRepository eventRepository;
    
    // Lecture seulement
    @Transactional(readOnly = true)
    public EventResponse getEvent(String id) {
        return eventRepository.findById(id)
            .map(eventMapper::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
    }
    
    // Écriture avec transaction
    public EventResponse createEvent(CreateEventRequest request) {
        Event event = eventMapper.toEntity(request);
        return eventMapper.toResponse(eventRepository.save(event));
    }
}

// ❌ Éviter
@Transactional // Sur tous les contrôleurs
@RestController
public class EventController { }
```

### Immutabilité & Records

```java
// ✅ DTOs immuables avec records
public record EventResponse(
    String id,
    String title,
    LocalDateTime createdAt
) { }

// ✅ Alternative - @Data (Lombok)
@Data
public class EventRequest {
    @NotBlank
    private String title;
    
    @NotNull
    private LocalDateTime startDate;
}

// ❌ À éviter - DTOs mutables sans getter/setter clairs
public class EventDto {
    public String title;
    public String description;
}
```

---

## 🧪 Tests

### Unit Tests

```java
// ✅ Test clair avec Given-When-Then
@ExtendWith(MockitoExtension.class)
class EventServiceTest {
    @Mock
    private EventRepository eventRepository;
    
    @InjectMocks
    private EventService eventService;
    
    @Test
    void should_return_event_when_exists() {
        // Given
        Event event = Event.builder().id("123").title("Test").build();
        when(eventRepository.findById("123")).thenReturn(Optional.of(event));
        
        // When
        EventResponse result = eventService.getEvent("123");
        
        // Then
        assertThat(result.getId()).isEqualTo("123");
        verify(eventRepository, times(1)).findById("123");
    }
    
    @Test
    void should_throw_ResourceNotFoundException_when_not_found() {
        // Given
        when(eventRepository.findById(any())).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(ResourceNotFoundException.class, 
            () -> eventService.getEvent("invalid"));
    }
}

// ✅ Utiliser AssertJ pour lisibilité
assertThat(events)
    .hasSize(2)
    .allMatch(e -> e.getTitle() != null)
    .extracting(Event::getId)
    .contains("1", "2");
```

### Integration Tests

```java
// ✅ Tests d'intégration avec @SpringBootTest
@SpringBootTest
@ActiveProfiles("test")
@Sql("/test-data.sql")
class EventControllerIntegrationTest {
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void should_return_event_with_200_status() {
        ResponseEntity<EventResponse> response = 
            restTemplate.getForEntity("/api/events/1", EventResponse.class);
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getTitle()).isEqualTo("Test Event");
    }
}
```

### Mocks & Stubbing

```java
// ✅ Argument matchers clairs
when(repository.findById(eq("123"))).thenReturn(Optional.of(event));
when(repository.save(any(Event.class))).thenReturn(event);

// ✅ Vérifier les appels
verify(repository, times(1)).save(any());
verify(repository, never()).delete(any());

// ❌ Éviter - mocks excessifs
// Trop de mocks rend le test fragile et peu fiable
```

---

## 🔌 Patterns Spring Courants

### REST Controllers

```java
// ✅ Controller bien structuré
@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {
    private final EventService eventService;
    
    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getEvent(@PathVariable String id) {
        return ResponseEntity.ok(eventService.getEvent(id));
    }
    
    @PostMapping
    public ResponseEntity<EventResponse> createEvent(@RequestBody @Valid CreateEventRequest request) {
        EventResponse created = eventService.createEvent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<EventResponse> updateEvent(
            @PathVariable String id,
            @RequestBody @Valid UpdateEventRequest request) {
        return ResponseEntity.ok(eventService.updateEvent(id, request));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable String id) {
        eventService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }
}

// ❌ À éviter
@PostMapping("/event")
public Event saveEvent(Event event) { } // Pas de validation, type mutant
```

### Validation

```java
// ✅ Validation d'input avec Jakarta Validation
public record CreateEventRequest(
    @NotBlank(message = "Title cannot be blank")
    @Size(min = 3, max = 200)
    String title,
    
    @NotNull
    @FutureOrPresent
    LocalDateTime startDate
) { }

// ✅ Custom validators
@ValidEventDateRange
public record DateRangeRequest(
    LocalDateTime startDate,
    LocalDateTime endDate
) { }

// ❌ À éviter - validation manuelle dans le service
public void createEvent(EventRequest request) {
    if (request.getTitle() == null || request.getTitle().isEmpty()) {
        throw new IllegalArgumentException("Title required");
    }
}
```

### Logging

```java
// ✅ SLF4J avec @Slf4j
@Service
@Slf4j
public class EventService {
    public void createEvent(CreateEventRequest request) {
        log.info("Creating event: title={}", request.title());
        
        try {
            Event event = // ... create
            log.debug("Event created with ID: {}", event.getId());
        } catch (Exception e) {
            log.error("Failed to create event", e);
            throw new ApplicationException("Creation failed", e);
        }
    }
}

// ❌ À éviter
System.out.println("Event created");
System.err.println("Error: " + e.getMessage());
logger = LoggerFactory.getLogger(EventService.class);
```

### Exception Handling

```java
// ✅ Custom exceptions explicites
public class EventNotFoundException extends RuntimeException {
    public EventNotFoundException(String id) {
        super("Event not found: " + id);
    }
}

// ✅ Global exception handler
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(EventNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(EventNotFoundException e) {
        log.warn("Resource not found: {}", e.getMessage());
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(new ErrorResponse(e.getMessage(), "RESOURCE_NOT_FOUND"));
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors()
            .stream()
            .map(f -> f.getField() + ": " + f.getDefaultMessage())
            .collect(Collectors.joining(", "));
        
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(new ErrorResponse(message, "VALIDATION_ERROR"));
    }
}

// ❌ À éviter
throw new Exception("Something went wrong"); // Trop générique
try {
    // ...
} catch (Exception e) {
    // Swallow silently
}
```

### Mappers (MapStruct)

```java
// ✅ Mappers déclaratifs
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface EventMapper {
    EventResponse toResponse(Event event);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Event toEntity(CreateEventRequest request);
    
    List<EventResponse> toResponseList(List<Event> events);
}

// Usage
@Service
@RequiredArgsConstructor
public class EventService {
    private final EventMapper mapper;
    
    public EventResponse create(CreateEventRequest request) {
        Event entity = mapper.toEntity(request);
        Event saved = repository.save(entity);
        return mapper.toResponse(saved);
    }
}

// ❌ À éviter - mapping manuel
EventResponse response = new EventResponse();
response.setId(entity.getId());
response.setTitle(entity.getTitle());
// ... etc
```

## 📋 Configuration & Properties

```yaml
# ✅ Externaliser toute configuration
spring:
  application:
    name: event-service
  datasource:
    url: ${DATABASE_URL}
    username: ${DATABASE_USER}
    password: ${DATABASE_PASSWORD}
  jpa:
    show-sql: false
    
server:
  port: ${SERVER_PORT:8080}
  servlet:
    context-path: /
```

```java
// ✅ Configuration typée
@Configuration
@ConfigurationProperties(prefix = "app")
@Data
public class AppProperties {
    private int maxEvents;
    private String apiKey;
}

// ❌ À éviter - valeurs en dur
private static final String API_KEY = "secret123";
private int MAX_EVENTS = 100;
```

## 📚 SOLID Principles

```java
// ✅ Single Responsibility
@Service
public class EventService {
    // Responsabilité métier uniquement
}

// ✅ Open/Closed - Extensible via abstraction
public interface NotificationStrategy {
    void notify(Event event);
}

@Service
public class EmailNotificationStrategy implements NotificationStrategy {
    @Override
    public void notify(Event event) { }
}

// ✅ Liskov Substitution
List<NotificationStrategy> strategies = List.of(
    new EmailNotificationStrategy(),
    new SmsNotificationStrategy()
);

// ✅ Interface Segregation
public interface EventRepository extends JpaRepository<Event, String> { }
public interface EventService { 
    EventResponse getEvent(String id);
}

// ✅ Dependency Inversion
@Service
@RequiredArgsConstructor
public class EventOrchestrator {
    private final EventService eventService;      // Dépend d'abstraction
    private final NotificationStrategy notifier;  // Dépend d'interface
}

// ❌ À éviter - violation du DIP
public class EventOrchestrator {
    private final EmailNotificationService emailService = new EmailNotificationService();
    // Dépend d'implémentation concrète
}
```

## 🎯 Checklist de Développement

Avant de commiter, vérifier :
- [ ] Code compile sans warnings
- [ ] Tous les tests passent (unit + integration)
- [ ] Couverture de tests > 80%
- [ ] Pas de code mort ou imports inutiles
- [ ] Messages d'erreur clairs et informatifs
- [ ] Logging approprié (SLF4J, pas System.out)
- [ ] Configuration externalisée (pas de valeurs en dur)
- [ ] JavaDoc sur les API publiques
- [ ] Gestion des exceptions propre (custom exceptions)
- [ ] Pas de null pointers (utiliser Optional)
- [ ] Respects des conventions REST (GET/POST/PUT/DELETE)
- [ ] Validation des inputs
- [ ] Transactions correctement gérées (@Transactional)

## 🚫 Anti-patterns à Éviter

```java
// ❌ Null pointers
if (event != null && event.getTitle() != null) { }

// ✅ Utiliser Optional
Optional.ofNullable(event)
    .map(Event::getTitle)
    .ifPresent(title -> System.out.println(title));

// ❌ Service Locator
EventService service = ServiceLocator.getEventService();

// ✅ Dependency Injection
@RequiredArgsConstructor
public class Controller {
    private final EventService service;
}

// ❌ God Class
@Service
public class UniversalService {
    // Fait tout : events, users, notifications, payments...
}

// ✅ Responsabilité unique
@Service
public class EventService { }

@Service
public class NotificationService { }

// ❌ Comments inutiles
int x = 5; // Set x to 5
String name = "John"; // The person's name

// ✅ Code autoexplicatif
int maxEventCapacity = 5;
String organizerName = "John";
```
