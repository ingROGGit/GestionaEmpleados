package com.gestion.empleados.controller;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.commons.compress.utils.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.gestion.empleados.entity.BajasSINAVIDFilesEntity;
import com.gestion.empleados.entity.BloqueadosValesFilesEntity;
import com.gestion.empleados.entity.CierreDiarioFilesEntity;
import com.gestion.empleados.entity.FirmaValesFilesEntity;
import com.gestion.empleados.entity.QuincenaCatEntity;
import com.gestion.empleados.entity.ValesDespensaEntity;
import com.gestion.empleados.repository.BloqueadosValesRepository;
import com.gestion.empleados.repository.CierreDiarioFilesRepository;
import com.gestion.empleados.repository.FirmaValesFilesRepository;
import com.gestion.empleados.repository.QuincenasCatRepositoryJPA;
import com.gestion.empleados.repository.ValesDespensaRepositoryJPA;
import com.gestion.empleados.utils.PageRender;
import com.gestion.empleados.utils.reports.ExportValesBloqueos;
import com.gestion.empleados.utils.reports.ExportValesCierreDiario;
import com.gestion.empleados.utils.reports.ExportValesFirmas;
import com.lowagie.text.DocumentException;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@Controller
public class ValesDespensaController {
	@Autowired
	private ValesDespensaRepositoryJPA valesDespensaJPA;
	@Autowired
	private QuincenasCatRepositoryJPA quincenasCatJPA;
	@Autowired
	private BloqueadosValesRepository bloqueadosJPA;
	@Autowired
	private CierreDiarioFilesRepository cierrediarioJPA;
	@Autowired
	private FirmaValesFilesRepository firmavalesFileJPA;
	@GetMapping("ValesDespensa/entregaTarValesDespensa")
	public String listarValesDespensa(@RequestParam(name = "page", defaultValue = "0") int page, Model model) {
		Pageable pageRequest = PageRequest.of(page, 5000);
		Page<ValesDespensaEntity> lvalesDespensa = null;
		List<String> LquincenasCat = this.quincenasCatJPA.findByIdQNALik();
		java.sql.Date fechaSqlHoy = java.sql.Date.valueOf(java.time.LocalDate.now());
		String quincenasCat = this.quincenasCatJPA.findQNAVALE(fechaSqlHoy);
		QuincenaCatEntity quinShearch = this.quincenasCatJPA.findByIdQNA(quincenasCat);
		if (quinShearch != null) {
			lvalesDespensa = this.valesDespensaJPA.findByQuinCat(quinShearch, pageRequest);
		} else {
			lvalesDespensa = this.valesDespensaJPA.findAll(pageRequest);
		}
		PageRender<ValesDespensaEntity> pageRender = new PageRender<>("/ValesDespensa/entregaTarValesDespensa",
				lvalesDespensa);
		model.addAttribute("titulo", "Listado Vales de Despensa");
		model.addAttribute("totalVales", this.valesDespensaJPA.count());
		model.addAttribute("valesEntregados", this.valesDespensaJPA.countByEntregadoIsTrue());
		model.addAttribute("valesPendientes", this.valesDespensaJPA.countByEntregadoIsFalse());
		model.addAttribute("lvalesDespensa", lvalesDespensa);
		model.addAttribute("page", pageRender);
		model.addAttribute("LquincenasCat", LquincenasCat);
		model.addAttribute("quincenasCat", quincenasCat);
		return "valesDespensa/listarValesDespensa";
	}

	@PostMapping("ValesDespensa/entregaTarValesDespensa")
	public String listarValesDespensaPost(@RequestParam(name = "page", defaultValue = "0") int page, Model model,
			@RequestParam(required = false) String quinCatSelectPost) {
		Pageable pageRequest = PageRequest.of(page, 5000);
		Page<ValesDespensaEntity> lvalesDespensa = null;
		List<String> LquincenasCat = this.quincenasCatJPA.findByIdQNALik();
		QuincenaCatEntity quinShearch = this.quincenasCatJPA.findByIdQNA(quinCatSelectPost);
		if (quinShearch != null) {
			lvalesDespensa = this.valesDespensaJPA.findByQuinCat(quinShearch, pageRequest);
		} else {
			lvalesDespensa = this.valesDespensaJPA.findAll(pageRequest);
		}
		PageRender<ValesDespensaEntity> pageRender = new PageRender<>("/ValesDespensa/entregaTarValesDespensa",
				lvalesDespensa);
		model.addAttribute("titulo", "Listado Vales de Despensa");
		model.addAttribute("totalVales", this.valesDespensaJPA.count());
		model.addAttribute("valesEntregados", this.valesDespensaJPA.countByEntregadoIsTrue());
		model.addAttribute("valesPendientes", this.valesDespensaJPA.countByEntregadoIsFalse());
		model.addAttribute("lvalesDespensa", lvalesDespensa);
		model.addAttribute("page", pageRender);
		model.addAttribute("LquincenasCat", LquincenasCat);
		model.addAttribute("quincenasCat", quinCatSelectPost);
		return "valesDespensa/listarValesDespensa";
	}

	@GetMapping("ValesDespensa/entregaTarjeta/{id}")
	public String entregaTarjeta(@PathVariable(value = "id") UUID id, Map<String, Object> modelo,
			RedirectAttributes flash) {
		Optional<ValesDespensaEntity> valeDespensa = this.valesDespensaJPA.findById(id);
		modelo.put("valeDespensa", valeDespensa.get());
		modelo.put("titulo", "Entrega Tarjeta de Vales");
		return "valesDespensa/entregaTarjetaModal";
	}

	@PostMapping("ValesDespensa/entregarTarjeta")
	public String entregarTarjeta(@Valid ValesDespensaEntity valeAdd, Map<String, Object> modelo,
			RedirectAttributes flash) {
		LocalDateTime hoy = LocalDateTime.now();
		ValesDespensaEntity valeDespensa = this.valesDespensaJPA.getById(valeAdd.getId());
		System.out.println("Se validan:" + valeAdd.getFolio() + "!=" + valeAdd.getScaner());
		if (!valeAdd.getFolio().trim().equals(valeAdd.getScaner().trim())) {
			flash.addFlashAttribute("error",
					"La tarjeta no conincide " + valeAdd.getFolio() + " con:" + valeAdd.getScaner());
			return "redirect:/ValesDespensa/entregaTarValesDespensa";
		}
		valeDespensa.setFechaEntrega(hoy);
		valeDespensa.setScaner(valeAdd.getScaner());
		valeDespensa.setEntregado(true);
		this.valesDespensaJPA.save(valeDespensa);
		flash.addFlashAttribute("success", "Tarjeta entregada al empleado: " + valeDespensa.getEmpleado().getId() + " "
				+ valeDespensa.getEmpleado().getNombre());
		return "redirect:/ValesDespensa/entregaTarValesDespensa";
	}

	@GetMapping("ValesDespensa/bloqueoTarjeta/{id}")
	public String bloqueoTarjeta(@PathVariable(value = "id") UUID id, Map<String, Object> modelo,
			RedirectAttributes flash) {
		ValesDespensaEntity valeDespensa = this.valesDespensaJPA.getById(id);
		valeDespensa.setBloqueo(true);
		this.valesDespensaJPA.save(valeDespensa);
		flash.addFlashAttribute("success", "Tarjeta entregada al empleado: " + valeDespensa.getEmpleado().getId() + " "
				+ valeDespensa.getEmpleado().getNombre());
		return "redirect:/ValesDespensa/entregaTarValesDespensa";
	}

	@GetMapping("ValesDespensa/verDetallesVales/{id}")
	public String DetalleTarjetaModal(@PathVariable(value = "id") UUID id, Map<String, Object> modelo,
			RedirectAttributes flash) {
		Optional<ValesDespensaEntity> valeDespensa = this.valesDespensaJPA.findById(id);
		modelo.put("valeDespensa", valeDespensa.get());
		modelo.put("titulo", "Detalles Tarjeta de Vales");
		return "valesDespensa/DetalleTarjetaModal";
	}

	@GetMapping("ValesDespensa/listaValesAddLote")
	public String registraValesDespensa(Model model) {
		List<ValesDespensaEntity> lvalesDespensa = this.valesDespensaJPA.findAll();
		model.addAttribute("titulo", "Listado Vales de Despensa");
		model.addAttribute("totalVales", this.valesDespensaJPA.count());
		model.addAttribute("valesEntregados", this.valesDespensaJPA.countByEntregadoIsTrue());
		model.addAttribute("lvalesDespensa", lvalesDespensa);
		return "valesDespensa/listaValesAddLote";
	}

	@GetMapping("ValesDespensa/registraLote/{id}")
	public String registraLote(@PathVariable(value = "id") UUID id, Map<String, Object> modelo,
			RedirectAttributes flash) {
		Optional<ValesDespensaEntity> valeDespensa = this.valesDespensaJPA.findById(id);
		modelo.put("valeDespensa", valeDespensa.get());
		modelo.put("titulo", "Registrar Datos");
		return "valesDespensa/registraDatos";
	}

	@PostMapping("ValesDespensa/registraDatos")
	public String registraDatos(@Valid ValesDespensaEntity valeAdd, Map<String, Object> modelo,
			RedirectAttributes flash) {
		ValesDespensaEntity valeDespensa = this.valesDespensaJPA.getById(valeAdd.getId());
		valeDespensa.setEntregado(false);
		valeDespensa.setNLote(valeAdd.getNLote());
		this.valesDespensaJPA.save(valeDespensa);
		flash.addFlashAttribute("success", "Lote registrado al empleado: " + valeDespensa.getEmpleado().getId() + " "
				+ valeDespensa.getEmpleado().getNombre());
		return "redirect:/ValesDespensa/listaValesAddLote";
	}

	@GetMapping("ValesDespensa/excelFirmas/{quinCatSelectPost}")
	public void excelFirmas(@PathVariable(value = "quinCatSelectPost") String id,
			@RequestParam(value = "NOficio") String NOficio, Map<String, Object> modelo, RedirectAttributes flash,
			HttpServletResponse respons) throws Exception {
		File dirUsu = new File(SecurityContextHolder.getContext().getAuthentication().getName());
		LocalDate hoy = LocalDate.now();
		List<Integer> lLotes = this.valesDespensaJPA.findByFolios(id);
		respons.setContentType("application/zip");
		respons.setHeader("Content-Disposition", "attachment; filename=\"ValesFirmas-" + id + "-" + hoy + ".zip\"");
		try (ZipOutputStream zipOut = new ZipOutputStream(respons.getOutputStream())) {
			for (Integer l : lLotes) {
				File file = new File(dirUsu.getAbsolutePath() + "//ValesFirmas-Lote-" + l.toString() + "-"
						+ hoy.toString() + ".xlsx");
				List<ValesDespensaEntity> lValesPendientes = this.valesDespensaJPA.findBynLoteAndQuinCat_idQNA(l, id);
				ExportValesFirmas exportFirmas = new ExportValesFirmas(file.getAbsolutePath(), lValesPendientes, id,
						NOficio);
				exportFirmas.run();
				if (file.exists() && file.canWrite()) {
					// Agregar cada Excel como una entrada dentro del ZIP
					ZipEntry zipEntry = new ZipEntry(file.getName());
					zipOut.putNextEntry(zipEntry);

					try (InputStream inputStream = new FileInputStream(file)) {
						IOUtils.copy(inputStream, zipOut);
					}
					zipOut.closeEntry();
					FirmaValesFilesEntity firmaFiles=FirmaValesFilesEntity.builder().fileName(file.getName())
						.fileAcuse(Files.readAllBytes(file.toPath())).fechaCarga(new Date()).build();
					this.firmavalesFileJPA.save(firmaFiles);
					file.delete(); // Borrar el archivo temporal del servidor
				}
			}
			zipOut.finish();
			respons.flushBuffer();
		} catch (IOException e) {
			e.printStackTrace();
			throw new RuntimeException("Error al generar el archivo ZIP de vales", e);
		}

	}

	@GetMapping("ValesDespensa/excelCierreDiario/{quinCatSelectPost}")
	public void excelCierreDiario(@PathVariable(value = "quinCatSelectPost") String id,
			@RequestParam(value = "recibeName") String recibeName, @RequestParam(value = "recibePue") String recibePue,
			@RequestParam(value = "testigoName") String testigoName,
			@RequestParam(value = "testigoPue") String testigoPue, @RequestParam(value = "NOficio") String NOficio,
			Map<String, Object> modelo, RedirectAttributes flash, HttpServletResponse respons) throws Exception {
		File dirUsu = new File(SecurityContextHolder.getContext().getAuthentication().getName());
		LocalDate hoy = LocalDate.now();
		File file = new File(dirUsu.getAbsolutePath() + "//CierreDiario-" + hoy.toString() + ".xlsx");
		List<ValesDespensaEntity> lValesPendientes = this.valesDespensaJPA.findByEntregadoIsFalseAndQuinCat_idQNA(id);
		ExportValesCierreDiario exportcierreDiario = new ExportValesCierreDiario(file.getAbsolutePath(),
				lValesPendientes, id, recibeName, recibePue, testigoName, testigoPue, NOficio);
		exportcierreDiario.run();
		if (file.exists() && file.canWrite()) {
			respons.setContentType("application/octet-stream");
			String cabecera = "Content-Disposition";
			String valor = "attachment; filename=" + file.getName();
			respons.setHeader(cabecera, valor);
			try (InputStream inputStream = new FileInputStream(file);
					ServletOutputStream outputStream = respons.getOutputStream()) {
				IOUtils.copy(inputStream, outputStream);
				respons.flushBuffer();
				inputStream.close();
				CierreDiarioFilesEntity cierrefile=CierreDiarioFilesEntity.builder().fileName(file.getName())
				.fileAcuse(Files.readAllBytes(file.toPath())).fechaCarga(new Date()).build();
				this.cierrediarioJPA.save(cierrefile);
				file.delete();
//					return "redirect:/empleados/listarEmpleados";
			} catch (IOException e) {
				e.printStackTrace();
				throw new RuntimeException("Error writing file to response", e);
			}
		} 
	}
	@GetMapping("ValesDespensa/excelBloqueos/{quinCatSelectPost}")
	public void excelBloqueos(@PathVariable(value = "quinCatSelectPost") String id,
			Map<String, Object> modelo, RedirectAttributes flash, HttpServletResponse respons) throws Exception {
		File dirUsu = new File(SecurityContextHolder.getContext().getAuthentication().getName());
		LocalDate hoy = LocalDate.now();
		File file = new File(dirUsu.getAbsolutePath() + "//Bloqueos-" + hoy.toString() + ".xlsx");
		List<ValesDespensaEntity> lValesPendientes = this.valesDespensaJPA.findByBloqueoIsTrueAndQuinCat_idQNA(id);
		ExportValesBloqueos exportBloqueos = new ExportValesBloqueos(file.getAbsolutePath(),lValesPendientes, id);
		exportBloqueos.run();
		if (file.exists() && file.canWrite()) {
			respons.setContentType("application/octet-stream");
			String cabecera = "Content-Disposition";
			String valor = "attachment; filename=" + file.getName();
			respons.setHeader(cabecera, valor);
			try (InputStream inputStream = new FileInputStream(file);
					ServletOutputStream outputStream = respons.getOutputStream()) {
				IOUtils.copy(inputStream, outputStream);
				respons.flushBuffer();
				inputStream.close();
				BloqueadosValesFilesEntity bloqueadosfile=BloqueadosValesFilesEntity.builder().fileName(file.getName())
						.fileAcuse(Files.readAllBytes(file.toPath())).fechaCarga(new Date()).build();
						this.bloqueadosJPA.save(bloqueadosfile);
				file.delete();
//					return "redirect:/empleados/listarEmpleados";
			} catch (IOException e) {
				e.printStackTrace();
				throw new RuntimeException("Error writing file to response", e);
			}
		} 
	}
	
	@GetMapping({ "/ValesDespensa/ListaFilesCierreDiario" })
	public String ListaFilesBajas(@RequestParam(name = "page", defaultValue = "0") int page, Model model) {
		Pageable pageRequest = PageRequest.of(page, 200);
		Page<CierreDiarioFilesEntity> lFiles = this.cierrediarioJPA.findAll(pageRequest);
		PageRender<CierreDiarioFilesEntity> pageRender = new PageRender<>("/GestionSINAVID/ListaFilesBajas",lFiles);
		model.addAttribute("files", lFiles);
		model.addAttribute("page", pageRender);
		model.addAttribute("titulo", "Lista de Cierre Diario");
		model.addAttribute("registros", lFiles.getTotalElements());
		return "valesDespensa/ListaFilesCierreDiario";
	}
	@GetMapping("/ValesDespensa/downloadFilesCierre/{id}")
	public void downloadFilesBajas(HttpServletResponse respons, @PathVariable(value = "id") UUID id)
			throws DocumentException, IOException {
		CierreDiarioFilesEntity file = this.cierrediarioJPA.getById(id);
		respons.setContentType("application/octet-stream");
		String cabecera = "Content-Disposition";
		String valor = "attachment; filename=" + file.getFileName();
		respons.setHeader(cabecera, valor);
		try (InputStream inputStream = new ByteArrayInputStream(file.getFileAcuse());
				ServletOutputStream outputStream = respons.getOutputStream()) {
			IOUtils.copy(inputStream, outputStream);
			respons.flushBuffer();
			inputStream.close();
		} catch (IOException e) {
			e.printStackTrace();
			throw new RuntimeException("Error writing file to response", e);
		}
	}
	@GetMapping({ "/ValesDespensa/ListaFilesFirmas" })
	public String ListaFilesFirmas(@RequestParam(name = "page", defaultValue = "0") int page, Model model) {
		Pageable pageRequest = PageRequest.of(page, 200);
		Page<FirmaValesFilesEntity> lFiles = this.firmavalesFileJPA.findAll(pageRequest);
		PageRender<FirmaValesFilesEntity> pageRender = new PageRender<>("/GestionSINAVID/ListaFilesBajas",lFiles);
		model.addAttribute("files", lFiles);
		model.addAttribute("page", pageRender);
		model.addAttribute("titulo", "Lista de Firmas");
		model.addAttribute("registros", lFiles.getTotalElements());
		return "valesDespensa/ListaFilesFirmas";
	}
	@GetMapping("/ValesDespensa/downloadFilesFirmas/{id}")
	public void downloadFilesFirmas(HttpServletResponse respons, @PathVariable(value = "id") UUID id)
			throws DocumentException, IOException {
		FirmaValesFilesEntity file = this.firmavalesFileJPA.getById(id);
		respons.setContentType("application/octet-stream");
		String cabecera = "Content-Disposition";
		String valor = "attachment; filename=" + file.getFileName();
		respons.setHeader(cabecera, valor);
		try (InputStream inputStream = new ByteArrayInputStream(file.getFileAcuse());
				ServletOutputStream outputStream = respons.getOutputStream()) {
			IOUtils.copy(inputStream, outputStream);
			respons.flushBuffer();
			inputStream.close();
		} catch (IOException e) {
			e.printStackTrace();
			throw new RuntimeException("Error writing file to response", e);
		}
	}
	@GetMapping({ "/ValesDespensa/ListaFilesBloqueos" })
	public String ListaFilesBloqueos(@RequestParam(name = "page", defaultValue = "0") int page, Model model) {
		Pageable pageRequest = PageRequest.of(page, 200);
		Page<BloqueadosValesFilesEntity> lFiles = this.bloqueadosJPA.findAll(pageRequest);
		PageRender<BloqueadosValesFilesEntity> pageRender = new PageRender<>("/GestionSINAVID/ListaFilesBloqueos",lFiles);
		model.addAttribute("files", lFiles);
		model.addAttribute("page", pageRender);
		model.addAttribute("titulo", "Lista de Bloqueados");
		model.addAttribute("registros", lFiles.getTotalElements());
		return "valesDespensa/ListaFilesBloqueos";
	}
	@GetMapping("/ValesDespensa/downloadFilesBloqueados/{id}")
	public void downloadFilesBloqueados(HttpServletResponse respons, @PathVariable(value = "id") UUID id)
			throws DocumentException, IOException {
		BloqueadosValesFilesEntity file = this.bloqueadosJPA.getById(id);
		respons.setContentType("application/octet-stream");
		String cabecera = "Content-Disposition";
		String valor = "attachment; filename=" + file.getFileName();
		respons.setHeader(cabecera, valor);
		try (InputStream inputStream = new ByteArrayInputStream(file.getFileAcuse());
				ServletOutputStream outputStream = respons.getOutputStream()) {
			IOUtils.copy(inputStream, outputStream);
			respons.flushBuffer();
			inputStream.close();
		} catch (IOException e) {
			e.printStackTrace();
			throw new RuntimeException("Error writing file to response", e);
		}
	}
}
