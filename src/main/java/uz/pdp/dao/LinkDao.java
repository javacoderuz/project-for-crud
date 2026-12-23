package uz.pdp.dao;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import uz.pdp.entity.Link;

import java.util.List;
import java.util.Optional;

@Repository
public class LinkDao {

    private final JdbcTemplate jdbcTemplate;
    private final int pageSize;
    // file_name -> fileName avtomatik moslanadi
    private final RowMapper<Link> rowMapper = new BeanPropertyRowMapper<>(Link.class);

    public LinkDao(JdbcTemplate jdbcTemplate, @Value("${app.page-size}") int pageSize) {
        this.jdbcTemplate = jdbcTemplate;
        this.pageSize = pageSize;
    }

    public List<Link> findAll(String search, int page) {
        var sql = """
                select * from links
                where title ilike ? or link ilike ?
                order by id desc
                limit ? offset ?
                """;
        String like = "%" + search + "%";
        return jdbcTemplate.query(sql, rowMapper, like, like, pageSize, (long) (page - 1) * pageSize);
    }

    public int countPages(String search) {
        String like = "%" + search + "%";
        Integer count = jdbcTemplate.queryForObject(
                "select count(*) from links where title ilike ? or link ilike ?", Integer.class, like, like);
        return Math.max(1, (int) Math.ceil(count / (double) pageSize));
    }

    public Optional<Link> findById(Integer id) {
        return jdbcTemplate.query("select * from links where id = ?", rowMapper, id).stream().findFirst();
    }

    /** Yangi yozuv id sini qaytaradi. */
    public Integer save(Link l) {
        var sql = """
                insert into links (link, title, description, file_name, original_name)
                values (?, ?, ?, ?, ?) returning id
                """;
        return jdbcTemplate.queryForObject(sql, Integer.class,
                l.getLink(), l.getTitle(), l.getDescription(), l.getFileName(), l.getOriginalName());
    }

    public void update(Link l) {
        var sql = """
                update links set link = ?, title = ?, description = ?, file_name = ?, original_name = ?
                where id = ?
                """;
        jdbcTemplate.update(sql, l.getLink(), l.getTitle(), l.getDescription(),
                l.getFileName(), l.getOriginalName(), l.getId());
    }

    public void delete(Integer id) {
        jdbcTemplate.update("delete from links where id = ?", id);
    }
}
