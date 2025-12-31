package jersey;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.Category;
import model.Item;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import repository.CategoryRepository;
import repository.ItemRepository;

import java.sql.Timestamp;

@Component
@Path("/categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoryJerseyResource {
    
    @Autowired
    private CategoryRepository categoryRepo;
    
    @Autowired
    private ItemRepository itemRepo;

    @GET
    public Page<Category> getAll(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("50") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return categoryRepo.findAll(pageable);
    }

    @GET
    @Path("/{id}")
    public Category getOne(@PathParam("id") Long id) {
        return categoryRepo.findById(id)
            .orElseThrow(() -> new NotFoundException("Category not found: " + id));
    }

    @GET
    @Path("/{id}/items")
    public Page<Item> getCategoryItems(
            @PathParam("id") Long id,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("50") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return itemRepo.findByCategoryId(id, pageable);
    }

    @POST
    public Response create(Category c) {
        c.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        Category saved = categoryRepo.save(c);
        return Response.status(Response.Status.CREATED).entity(saved).build();
    }

    @PUT
    @Path("/{id}")
    public Category update(@PathParam("id") Long id, Category c) {
        Category existing = categoryRepo.findById(id)
            .orElseThrow(() -> new NotFoundException("Category not found: " + id));
        existing.setCode(c.getCode());
        existing.setName(c.getName());
        existing.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return categoryRepo.save(existing);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        if (!categoryRepo.existsById(id)) {
            throw new NotFoundException("Category not found: " + id);
        }
        categoryRepo.deleteById(id);
        return Response.noContent().build();
    }
}

