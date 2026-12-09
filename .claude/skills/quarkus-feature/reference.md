# quarkus-feature templates

Replace `Product` / `products` with the real entity. Imports omitted for brevity; keep them explicit (no wildcard imports — Spotless removes unused ones).

## Entity

```java
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "products")
public class Product {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", nullable = false)
  private Integer id;

  @Column(name = "name", nullable = false, length = 100)
  private String name;

  @Column(name = "price", nullable = false, precision = 10, scale = 2)
  private BigDecimal price;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "category_id", nullable = false)
  private Category category;

  @Column(name = "status", nullable = false, length = 1)
  private String status;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at")
  private LocalDateTime updatedAt;
}
```

Relations: always `FetchType.LAZY`; when a response needs the related entity, use a `join fetch` query in the repository to avoid N+1.

## Repository

```java
@ApplicationScoped
public class ProductRepository implements PanacheRepositoryBase<Product, Integer> {

  private static final String ENABLED = "A";

  public List<Product> findAllEnabled() {
    return find("status = :status", Parameters.with("status", ENABLED)).list();
  }

  public Optional<Product> findEnabledById(Integer id) {
    return find("id = :id and status = :status",
            Parameters.with("id", id).and("status", ENABLED))
        .firstResultOptional();
  }

  public boolean existsEnabledByName(String name, Integer excludeId) {
    return count("lower(name) = lower(:name) and status = :status and (:excludeId is null or id <> :excludeId)",
            Parameters.with("name", name).and("status", ENABLED).and("excludeId", excludeId))
        > 0;
  }
}
```

## DTOs

```java
public record ProductRequest(
    @NotBlank @Size(max = 100) @Pattern(regexp = "^[\\p{L}0-9 .,'´-]+$") String name,
    @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal price,
    @NotNull @Positive Integer categoryId) {}

public record ProductResponse(Integer id, String name) {}

public record ProductOverviewResponse(Integer id, String name, BigDecimal price) {}

public record ProductDetailResponse(
    Integer id, String name, BigDecimal price, Integer categoryId, LocalDateTime createdAt) {}
```

## Mapper

```java
@Mapper(
    componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
    unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProductMapper {

  ProductOverviewResponse toOverviewResponse(Product product);

  @Mapping(target = "categoryId", source = "category.id")
  ProductDetailResponse toDetailResponse(Product product);

  ProductResponse toResponse(Product product);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "category", ignore = true) // resolved in the service
  @Mapping(target = "status", constant = "A")
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  Product toEntity(ProductRequest request);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "category", ignore = true)
  @Mapping(target = "status", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  void updateEntity(@MappingTarget Product product, ProductRequest request);
}
```

## Service (target style: global exception mapper exists)

```java
@RequiredArgsConstructor
@ApplicationScoped
public class ProductServiceImpl implements ProductService {

  private final ProductRepository productRepository;
  private final CategoryRepository categoryRepository;
  private final ProductMapper productMapper;

  @Override
  public List<ProductOverviewResponse> findAll() {
    return productRepository.findAllEnabled().stream()
        .map(productMapper::toOverviewResponse)
        .toList();
  }

  @Override
  public ProductDetailResponse findById(Integer id) {
    return productRepository.findEnabledById(id)
        .map(productMapper::toDetailResponse)
        .orElseThrow(() -> ExceptionCatalog.PRODUCT_NOT_FOUND.buildException(id));
  }

  @Transactional
  @Override
  public ProductResponse create(ProductRequest request) {
    if (productRepository.existsEnabledByName(request.name(), null)) {
      throw ExceptionCatalog.PRODUCT_NAME_ALREADY_EXISTS.buildException(request.name());
    }
    var category = categoryRepository.findEnabledById(request.categoryId())
        .orElseThrow(() -> ExceptionCatalog.CATEGORY_NOT_FOUND.buildException(request.categoryId()));

    var product = productMapper.toEntity(request);
    product.setCategory(category);
    productRepository.persist(product);
    return productMapper.toResponse(product);
  }

  @Transactional
  @Override
  public void deleteById(Integer id) {
    var product = productRepository.findEnabledById(id)
        .orElseThrow(() -> ExceptionCatalog.PRODUCT_NOT_FOUND.buildException(id));
    product.setStatus("E");
  }
}
```

## Resource

```java
@RequiredArgsConstructor
@ApplicationScoped
@Path("/products")
@Tag(name = "Products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductController {

  private final ProductService productService;

  @GET
  public RestResponse<List<ProductOverviewResponse>> findAll() {
    return RestResponse.ok(productService.findAll());
  }

  @GET
  @Path("/{id}")
  public RestResponse<ProductDetailResponse> findById(@PathParam("id") Integer id) {
    return RestResponse.ok(productService.findById(id));
  }

  @POST
  public RestResponse<ProductResponse> create(@Valid ProductRequest request, @Context UriInfo uriInfo) {
    var response = productService.create(request);
    var location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(response.id())).build();
    return RestResponse.created(location); // or ResponseBuilder.created(location).entity(response).build()
  }

  @DELETE
  @Path("/{id}")
  public RestResponse<Void> deleteById(@PathParam("id") Integer id) {
    productService.deleteById(id);
    return RestResponse.noContent();
  }
}
```

`RestResponse<T>` (from `org.jboss.resteasy.reactive`) lets SmallRye OpenAPI infer the success schema, so only error responses need `@APIResponse`.

## Flyway migration (SQL Server)

```sql
CREATE TABLE products (
    id          INT IDENTITY(1,1) NOT NULL CONSTRAINT pk_products PRIMARY KEY,
    name        NVARCHAR(100)     NOT NULL,
    price       DECIMAL(10,2)     NOT NULL,
    category_id INT               NOT NULL CONSTRAINT fk_products_categories REFERENCES categories(id),
    status      CHAR(1)           NOT NULL CONSTRAINT df_products_status DEFAULT 'A',
    created_at  DATETIME2         NOT NULL CONSTRAINT df_products_created_at DEFAULT SYSDATETIME(),
    updated_at  DATETIME2         NULL
);
CREATE INDEX ix_products_category_id ON products(category_id);
```

Name every constraint explicitly (`pk_`, `fk_`, `df_`, `uq_`, `ix_`) so later migrations can drop or alter them.
