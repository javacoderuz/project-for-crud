package uz.pdp.service;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import uz.pdp.aspect.Timed;
import uz.pdp.dao.LinkDao;
import uz.pdp.dto.LinkDto;
import uz.pdp.entity.Link;
import uz.pdp.exception.NotFoundException;

import java.io.IOException;
import java.util.List;

@Service
public class LinkService {

    private final LinkDao linkDao;
    private final FileService fileService;

    public LinkService(LinkDao linkDao, FileService fileService) {
        this.linkDao = linkDao;
        this.fileService = fileService;
    }

    @Timed
    public List<Link> findAll(String search, int page) {
        return linkDao.findAll(search, page);
    }

    public int countPages(String search) {
        return linkDao.countPages(search);
    }

    public Link findById(Integer id) {
        return linkDao.findById(id)
                .orElseThrow(() -> new NotFoundException("link.notFound", String.valueOf(id)));
    }

    public Integer create(LinkDto dto, MultipartFile file) throws IOException {
        Link link = new Link();
        copy(dto, link);
        attachFile(link, file);
        return linkDao.save(link);
    }

    public void update(Integer id, LinkDto dto, MultipartFile file) throws IOException {
        Link link = findById(id);
        String oldFile = link.getFileName();
        copy(dto, link);
        boolean replaced = attachFile(link, file);
        linkDao.update(link);
        if (replaced) {
            fileService.delete(oldFile);
        }
    }

    public void delete(Integer id) throws IOException {
        Link link = findById(id);
        linkDao.delete(id);
        fileService.delete(link.getFileName());
    }

    public Resource loadFile(Link link) {
        if (link.getFileName() == null) {
            throw new NotFoundException("error.file.notFound");
        }
        return fileService.load(link.getFileName());
    }

    private void copy(LinkDto dto, Link link) {
        link.setLink(dto.getLink());
        link.setTitle(dto.getTitle());
        link.setDescription(dto.getDescription());
    }

    private boolean attachFile(Link link, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return false;
        }
        link.setFileName(fileService.save(file));
        link.setOriginalName(StringUtils.getFilename(StringUtils.cleanPath(file.getOriginalFilename())));
        return true;
    }
}
