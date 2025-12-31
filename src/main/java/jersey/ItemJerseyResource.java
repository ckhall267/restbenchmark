package jersey;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.Item;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import repository.CategoryRepository;
import repository.ItemRepository;

import java.sql.Timestamp;

@Component
@Path("/items")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ItemJerseyResource {
    
    @Autowired
    private ItemRepository itemRepo;
    
    @Autowired
    private CategoryRepository categoryRepo;
    
    @Autowired(required = false)
    private Environment env;

    @GET
    public Page<Item> getAll(
            @QueryParam("categoryId") Long categoryId,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("50") int size) {
        Pageable pageable = PageRequest.of(page, size);
        
        if (categoryId != null) {
            // Check if JOIN FETCH mode is enabled
            boolean useJoinFetch = env != null && 
                "true".equalsIgnoreCase(env.getProperty("USE_JOIN_FETCH", "false"));
            
            if (useJoinFetch) {
                return itemRepo.findByCategoryIdWithJoinFetch(categoryId, pageable);
            } else {
                return itemRepo.findByCategoryId(categoryId, pageable);
            }
        }
        return itemRepo.findAll(pageable);
    }

    @GET
    @Path("/{id}")
    public Item getOne(@PathParam("id") Long id) {
        return itemRepo.findById(id)
            .orElseThrow(() -> new NotFoundException("Item not found: " + id));
    }

    @POST
    public Response create(Item item) {
        // Ensure category is loaded if provided
        if (item.getCategory() != null && item.getCategory().getId() != null) {
            item.setCategory(categoryRepo.findById(item.getCategory().getId())
                .orElseThrow(() -> new BadRequestException("Category not found")));
        }
        item.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        Item saved = itemRepo.save(item);
        return Response.status(Response.Status.CREATED).entity(saved).build();
    }

    @PUT
    @Path("/{id}")
    public Item update(@PathParam("id") Long id, Item item) {
        Item existing = itemRepo.findById(id)
            .orElseThrow(() -> new NotFoundException("Item not found: " + id));
        existing.setSku(item.getSku());
        existing.setName(item.getName());
        existing.setPrice(item.getPrice());
        existing.setStock(item.getStock());
        existing.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        if (item.getCategory() != null && item.getCategory().getId() != null) {
            existing.setCategory(categoryRepo.findById(item.getCategory().getId())
                .orElseThrow(() -> new BadRequestException("Category not found")));
        }
        return itemRepo.save(existing);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        if (!itemRepo.existsById(id)) {
            throw new NotFoundException("Item not found: " + id);
        }
        itemRepo.deleteById(id);
        return Response.noContent().build();
    }
}

