package uz.pdp.controller;

import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import uz.pdp.dto.LinkDto;
import uz.pdp.entity.Link;
import uz.pdp.service.LinkService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/links")
public class LinkController {

    private final LinkService linkService;

    public LinkController(LinkService linkService) {
        this.linkService = linkService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String search,
                       @RequestParam(defaultValue = "1") int page,
                       Model model) {
        page = Math.max(1, page);
        model.addAttribute("links", linkService.findAll(search, page));
        model.addAttribute("pages", linkService.countPages(search));
        model.addAttribute("page", page);
        model.addAttribute("search", search);
        return "link/list";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Integer id, Model model) {
        model.addAttribute("link", linkService.findById(id));
        return "link/view";
    }

    @GetMapping("/new")
    public String createPage(Model model) {
        model.addAttribute("linkDto", new LinkDto());
        return "link/form";
    }

    // BindingResult doim @Valid parametrdan KEYIN turishi shart
    @PostMapping("/new")
    public String create(@Valid @ModelAttribute LinkDto linkDto, BindingResult result,
                         @RequestParam(required = false) MultipartFile file,
                         RedirectAttributes redirect) throws IOException {
        if (result.hasErrors()) {
            return "link/form";
        }
        Integer id = linkService.create(linkDto, file);
        redirect.addFlashAttribute("success", "link.saved");
        return "redirect:/links/" + id;
    }

    @GetMapping("/{id}/edit")
    public String editPage(@PathVariable Integer id, Model model) {
        Link link = linkService.findById(id);
        model.addAttribute("linkDto", new LinkDto(link.getLink(), link.getTitle(), link.getDescription()));
        return "link/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute LinkDto linkDto, BindingResult result,
                         @RequestParam(required = false) MultipartFile file,
                         RedirectAttributes redirect) throws IOException {
        if (result.hasErrors()) {
            return "link/form";
        }
        linkService.update(id, linkDto, file);
        redirect.addFlashAttribute("success", "link.saved");
        return "redirect:/links/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirect) throws IOException {
        linkService.delete(id);
        redirect.addFlashAttribute("success", "link.deleted");
        return "redirect:/links";
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Integer id) {
        Link link = linkService.findById(id);
        Resource resource = linkService.loadFile(link);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(link.getOriginalName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(resource);
    }
}
