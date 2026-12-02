package com.gestion.empleados.utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.apache.commons.compress.utils.Lists;
import org.apache.commons.math3.analysis.function.Add;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.NumberToTextConverter;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.gestion.empleados.entity.AcuseFilesEntity;
import com.gestion.empleados.entity.AltaCuentasFilesEntity;
import com.gestion.empleados.entity.AltaSINAVIDFilesEntity;
import com.gestion.empleados.entity.AsignacionTurnoEntity;
import com.gestion.empleados.entity.BancosEntity;
import com.gestion.empleados.entity.CatCPJALEntity;
import com.gestion.empleados.entity.CuentasEntity;
import com.gestion.empleados.entity.DeduccionesEntity;
import com.gestion.empleados.entity.DetalleDeduccionesEntiy;
import com.gestion.empleados.entity.DetallePersepcionesEntity;
import com.gestion.empleados.entity.DomiciliosEntity;
import com.gestion.empleados.entity.Empleados;
import com.gestion.empleados.entity.ExtractoSINAVIDFilesEntity;
import com.gestion.empleados.entity.HistoricoExtSINAVIDEntity;
import com.gestion.empleados.entity.HorariosEntity;
import com.gestion.empleados.entity.ModSalSINAVIDFilesEntity;
import com.gestion.empleados.entity.MotivoTESONEntity;
import com.gestion.empleados.entity.PersepcionesEntity;
import com.gestion.empleados.entity.PuestosEntity;
import com.gestion.empleados.entity.QuincenaCatEntity;
import com.gestion.empleados.entity.QuincenasEntity;
import com.gestion.empleados.entity.ReglasDiasEntity;
import com.gestion.empleados.entity.SINAVIDEntity;
import com.gestion.empleados.entity.ServiciosEntity;
import com.gestion.empleados.entity.TESONESEntity;
import com.gestion.empleados.entity.TESONFilesEntity;
import com.gestion.empleados.entity.TipoNomTESONEntity;
import com.gestion.empleados.entity.TurnosEntity;
import com.gestion.empleados.entity.VacacionesEntity;
import com.gestion.empleados.entity.ValesDespensaEntity;
import com.gestion.empleados.repository.AcuseFileRepository;
import com.gestion.empleados.repository.AltaCuentasFileRepository;
import com.gestion.empleados.repository.AltaSINAVIDFileRepository;
import com.gestion.empleados.repository.AsignacionTurnosRepositoryJPA;
import com.gestion.empleados.repository.BancosRepositoryJPA;
import com.gestion.empleados.repository.CatCPJALRepositoryJPA;
import com.gestion.empleados.repository.CuentasRepositoryJPA;
import com.gestion.empleados.repository.CuentasRepositoryJPA;
import com.gestion.empleados.repository.DeduccionesRepositoryJPA;
import com.gestion.empleados.repository.DetalleDeduccionesRepositoryJPA;
import com.gestion.empleados.repository.DetallePersepcionesRepositoryJPA;
import com.gestion.empleados.repository.DomicilioRepositoryJPA;
import com.gestion.empleados.repository.EmpleadosRepositoryJPA;
import com.gestion.empleados.repository.ExtractoSINAVIDFilesRepository;
import com.gestion.empleados.repository.HistoricoExtSINAVIDRepository;
import com.gestion.empleados.repository.HorariosRepositoryJPA;
import com.gestion.empleados.repository.ModSalSINAVIDFileRepository;
import com.gestion.empleados.repository.MotivoTESONRepository;
import com.gestion.empleados.repository.PersepcionesRepositoryJPA;
import com.gestion.empleados.repository.PuestosRepositoryJPA;
import com.gestion.empleados.repository.QuincenaRepositoryJPA;
import com.gestion.empleados.repository.QuincenasCatRepositoryJPA;
import com.gestion.empleados.repository.ReglasDiasRepository;
import com.gestion.empleados.repository.SINAVIDRepositoryJPA;
import com.gestion.empleados.repository.ServiciosRepositoryJPA;
import com.gestion.empleados.repository.TESONFileRepository;
import com.gestion.empleados.repository.TESONRepository;
import com.gestion.empleados.repository.TipoNomTESONRepository;
import com.gestion.empleados.repository.TurnosRepositoryJPA;
import com.gestion.empleados.repository.VacacionesRepository;
import com.gestion.empleados.repository.ValesDespensaRepositoryJPA;
import com.gestion.empleados.service.EmpleadoService;

import jakarta.transaction.Transactional;

import java.math.RoundingMode;
import java.nio.file.Files;

@Service
public class ProcesaFileXLSXThread {
	@Autowired
	private EmpleadosRepositoryJPA empleadosJPA;
	@Autowired
	private TurnosRepositoryJPA trunosJPA;
	@Autowired
	private PuestosRepositoryJPA puestosJPA;
	@Autowired
	private ServiciosRepositoryJPA serviciosJPA;
	@Autowired
	private QuincenasCatRepositoryJPA quincenasCatJPA;
	@Autowired
	private PersepcionesRepositoryJPA persepcionesJPA;
	@Autowired
	private DeduccionesRepositoryJPA deduccionesJPA;
	@Autowired
	private BancosRepositoryJPA bancosJPA;
	@Autowired
	private CatCPJALRepositoryJPA catCPJALRepositoryJPA;
	@Autowired
	private DetallePersepcionesRepositoryJPA detallePerJPA;
	@Autowired
	private DetalleDeduccionesRepositoryJPA detalleDedJPA;
	@Autowired
	private QuincenaRepositoryJPA quincenaJPA;
	@Autowired
	private ProcesServiceTransactional procesTransactional;
	@Autowired
	private CuentasRepositoryJPA cuentasJPA;
	@Autowired
	private DomicilioRepositoryJPA domiJPA;
	@Autowired
	private SINAVIDRepositoryJPA sinavidJPA;
	@Autowired
	private AltaCuentasFileRepository acfileJPA;
	@Autowired
	private AltaSINAVIDFileRepository alsinfileJPA;
	@Autowired
	private ExtractoSINAVIDFilesRepository extraSINAVIDJPA;
	@Autowired
	private HistoricoExtSINAVIDRepository historicoExtJPA;
	@Autowired
	private HorariosRepositoryJPA horariosJPA;
	@Autowired
	private AsignacionTurnosRepositoryJPA asignaTurJPA;
	@Autowired
	private MotivoTESONRepository motivoTesonJPA;
	@Autowired
	private TESONFileRepository tesonFileJPA;
	@Autowired
	private MotivoTESONRepository motivoJPA;
	@Autowired
	private TipoNomTESONRepository tipoNomJPA;
	@Autowired
	private TESONRepository tesonJPA;
	@Autowired
	private ValesDespensaRepositoryJPA valesDespensaJPA;
	@Autowired
	private AcuseFileRepository acuseFileJPA;
	@Autowired
	private ModSalSINAVIDFileRepository modSalJPA;
	@Async
	public void run(File fileProces, String tipoCarga, String quinString, Date fechaCarga,String tipoVales) {
		try {
			OPCPackage pkg = null;
			Workbook Workbook = null;
			Sheet Sheet = null;
			try {
				LocalDate hoy = LocalDate.now();

				if (tipoCarga.equals("CALCU")) {
					AltaCuentasFilesEntity acfile = AltaCuentasFilesEntity.builder().alta(fileProces.getName())
							.fechaAlta(new Date()).fileAlta(Files.readAllBytes(fileProces.toPath())).build();
					this.acfileJPA.save(acfile);
				} else if (tipoCarga.equals("CALSINAVID")) {
					AltaSINAVIDFilesEntity alsinfile = AltaSINAVIDFilesEntity.builder().alta(fileProces.getName())
							.fechaAlta(new Date()).fileAlta(Files.readAllBytes(fileProces.toPath())).build();
					this.alsinfileJPA.save(alsinfile);
				}else if (tipoCarga.equals("CMODSAL")) {
					ModSalSINAVIDFilesEntity alsinfile = ModSalSINAVIDFilesEntity.builder().alta(fileProces.getName())
							.fechaAlta(new Date()).fileAlta(Files.readAllBytes(fileProces.toPath())).build();
					this.modSalJPA.save(alsinfile);
				}  else if (tipoCarga.equals("CACUSINAVID")) {
					Empleados emp = null;
					String namefilecorregido=fileProces.getName().trim();
					if (fileProces.getName().contains(" ")) {
						String[] getID = namefilecorregido.replace("-", " ").replace("_", " ").split(" ");
						emp = this.empleadosJPA.findById(Long.valueOf(getID[0]));
					} else if (fileProces.getName().contains("-")) {
						String[] getCURP = namefilecorregido.replace(" ", "-").replace("_", "-").split("-");
						emp = this.empleadosJPA.findByCurp(getCURP[1]);
					} else if (fileProces.getName().contains("_")) {
						String[] getCURP = namefilecorregido.replace(" ", "_").replace("-", "_").split("_");
						emp = this.empleadosJPA.findByCurp(getCURP[4]);
					}

					AcuseFilesEntity fileAcuse = this.acuseFileJPA.findByFileName(fileProces.getName());
					if (fileAcuse == null) {
						fileAcuse = AcuseFilesEntity.builder().fileName(fileProces.getName())
								.fileAcuse(Files.readAllBytes(fileProces.toPath())).fechaCarga(new Date())
								.tipo(quinString.charAt(0)).empleado(emp).build();
						this.acuseFileJPA.save(fileAcuse);
					}
				} else if (tipoCarga.equals("CTESON")) {
					TESONFilesEntity tfile = TESONFilesEntity.builder().alta(fileProces.getName()).fechaAlta(new Date())
							.fileAlta(Files.readAllBytes(fileProces.toPath())).build();
					this.tesonFileJPA.save(tfile);
					Workbook = WorkbookFactory.create(fileProces);
					for (int h = 0; h < Workbook.getNumberOfSheets(); h++) {
						Sheet = Workbook.getSheetAt(h);
						Row Row;
						int rows = Sheet.getLastRowNum();
						Row = Sheet.getRow(5);
						String[] tipo = Row.getCell(0).getStringCellValue().split(":");
						System.out.println(tipo[1].trim());
						TipoNomTESONEntity tipoN = this.tipoNomJPA.findByTipoEndingWith(tipo[1].trim());
						for (int r = 12; r <= rows; r++) {
							Row = Sheet.getRow(r);
							if (Row == null) {
								break;
							} else {
								if (Row.getCell(0) != null) {
									if (Row.getCell(0).getCellType() == CellType.NUMERIC) {
										Empleados empleado = this.empleadosJPA
												.findById(Row.getCell(0).getCellType() == CellType.NUMERIC
														? (long) Row.getCell(0).getNumericCellValue()
														: Long.valueOf(Row.getCell(0).getStringCellValue()));
										if (empleado != null) {
											Long folioCheque = Row.getCell(4).getCellType() == CellType.NUMERIC
													? (int) Row.getCell(4).getNumericCellValue()
													: Long.valueOf(Row.getCell(4).getStringCellValue());
											QuincenasEntity quin = this.quincenaJPA.findByEmpleadoQN_IdAndFolioQuinLike(
													empleado.getId(), String.valueOf(folioCheque));
											quin.setTeson(true);
											QuincenaCatEntity quinCat = this.quincenasCatJPA.findByIdQNA(quinString);
											MotivoTESONEntity motivo = this.motivoJPA.findByCodigo(
													String.valueOf(Row.getCell(6).getCellType() == CellType.NUMERIC
															? (int) Row.getCell(6).getNumericCellValue()
															: Integer.valueOf(Row.getCell(6).getStringCellValue())));
											TESONESEntity teson = TESONESEntity.builder().empleado(empleado)
													.quinCat(quinCat).quincena(quin).fechaRegistro(LocalDate.now())
													.motivoTESONEntity(motivo).tipoNomTESONEntity(tipoN)
													.estatus("GENERADO").file(tfile).build();
											this.tesonJPA.save(teson);
											this.quincenaJPA.save(quin);
										}
									} else if (Row.getCell(0).getStringCellValue().contains("OBSERVACIÓNES"))
										break;
								}
							}
						}
					}
				} else if (tipoCarga.equals("CVAL")) {
					Workbook = WorkbookFactory.create(fileProces);
					for (int h = 0; h < Workbook.getNumberOfSheets(); h++) {
						Sheet = Workbook.getSheetAt(h);
						Row Row;
						int rows = Sheet.getLastRowNum();
						for (int r = 1; r <= rows; r++) {
							Row = Sheet.getRow(r);
							if (Row == null) {
								break;
							} else {
								if (Row.getCell(0) != null) {
									if(tipoVales.equals("LA1")) {
									if (Row.getCell(0).getCellType() == CellType.STRING) {
										Empleados empleado = this.empleadosJPA
												.findByNombreCompleto(Row.getCell(0).getStringCellValue().trim());
										if (empleado != null) {
											ValesDespensaEntity vales = ValesDespensaEntity.builder().empleado(empleado)
													.folio(Row.getCell(2).getCellType() == CellType.NUMERIC
															? Long.toString((long) Row.getCell(2).getNumericCellValue())
															: Row.getCell(2).getStringCellValue())
													.importe(BigDecimal.valueOf(Row.getCell(3).getNumericCellValue())
															.setScale(2, RoundingMode.HALF_UP))
													.entregado(false).build();
											this.valesDespensaJPA.save(vales);
										}
									}
								}
									if(tipoVales.equals("LA2")) {
										if (Row.getCell(1).getCellType() == CellType.STRING) {
											Empleados empleado = this.empleadosJPA.findById(Row.getCell(4).getCellType() == CellType.NUMERIC
													? (long) Row.getCell(4).getNumericCellValue()
															: Long.valueOf(Row.getCell(4).getStringCellValue()));
											if (empleado != null) {
												ValesDespensaEntity vales = ValesDespensaEntity.builder().empleado(empleado)
														.folio(Row.getCell(1).getCellType() == CellType.NUMERIC
																? Long.toString((long) Row.getCell(1).getNumericCellValue())
																: Row.getCell(1).getStringCellValue())
														.importe(BigDecimal.valueOf(Row.getCell(2).getNumericCellValue())
																.setScale(2, RoundingMode.HALF_UP))
														.fechaRegistro(LocalDateTime.now())
														.fechaConsulta(new java.sql.Date(Row.getCell(3).getDateCellValue().getTime()))
														.entregado(false).build();
												this.valesDespensaJPA.save(vales);
											}
										}
									}
									if(tipoVales.equals("LA3")) {
										
									}
								}
							}
						}
					}
				} else if (tipoCarga.equals("CERRSINAVID")) {
					try (BufferedReader br = new BufferedReader(new FileReader(fileProces))) {
						String linea;
						while ((linea = br.readLine()) != null) {
							String[] valores = linea.split("\t");
							if (!valores[0].contains("archivoid")) {
								DateFormat df = new SimpleDateFormat("dd/MM/yyyy");
								SINAVIDEntity sinavid = this.sinavidJPA.findByEmpleado_Curp(valores[3]);
								if (sinavid != null) {
									sinavid.setFechaRespuesta(df.parse(valores[8]));
									if (sinavid.getPagaduria() == null
											&& !valores[10].contains("VIGENTE EN LA MISMA")) {
										sinavid.setEstatus("ERROR");
										sinavid.setError(valores[10]);
									} else {
										sinavid.setError(valores[10]);
										sinavid.setEstatus("ALTA");
									}
								} else {
									Empleados empleado = this.empleadosJPA.findByCurp(valores[3]);
									if (empleado != null) {
										sinavid = SINAVIDEntity.builder().fechaRespuesta(df.parse(valores[8]))
												.empleado(empleado).estatus("ERROR").error(valores[10]).build();
									}
								}
								if (sinavid != null)
									this.sinavidJPA.save(sinavid);
							}
						}
					} catch (Exception e) {
						throw new Exception(e);
					}
				} else {
					Workbook = WorkbookFactory.create(fileProces);
					for (int h = 0; h < Workbook.getNumberOfSheets(); h++) {
						Sheet = Workbook.getSheetAt(h);
						Row Row;
						int rows = Sheet.getLastRowNum();
						if (tipoCarga.equals("CBA")) {
							if (Sheet.getSheetName().equals("BANCOS")) {
								for (int r = 0; r <= rows; r++) {
									Row = Sheet.getRow(r);
									if (Row == null) {
										break;
									} else {
										BancosEntity banco = null;
										banco = this.bancosJPA.findByBanco(Row.getCell(0).getStringCellValue().trim());
										if (banco == null) {
											banco = BancosEntity.builder()
													.banco(Row.getCell(0).getStringCellValue().trim())
													.nombre(Row.getCell(1).getStringCellValue().trim()).build();
											this.bancosJPA.save(banco);
											this.bancosJPA.saveAndFlush(banco);
										}
									}
								}
							}
						}
						if (tipoCarga.equals("CCU")) {
							if (Sheet.getSheetName().equals("BASECOMPLETA")) {
								for (int r = 1; r <= rows; r++) {
									Row = Sheet.getRow(r);
									if (Row == null) {
										break;
									} else {
										CuentasEntity cuenta;
										System.out.println(Row.getCell(0).getCellType() == CellType.NUMERIC
												? (long) Row.getCell(0).getNumericCellValue()
												: Long.valueOf(Row.getCell(0).getStringCellValue()));
										Empleados empleado = this.empleadosJPA
												.findById(Row.getCell(0).getCellType() == CellType.NUMERIC
														? (long) Row.getCell(0).getNumericCellValue()
														: Long.valueOf(Row.getCell(0).getStringCellValue()));
										if (Row.getCell(6) != null && Row.getCell(6).getCellType() != CellType.BLANK) {
											BancosEntity banco = this.bancosJPA
													.findByBanco(Row.getCell(7).getStringCellValue());
											if (banco == null) {
												banco = BancosEntity.builder()
														.banco(Row.getCell(7).getStringCellValue())
														.nombre(Row.getCell(7).getStringCellValue()).build();
												this.bancosJPA.save(banco);
											}
											System.out.println("Valida Cuenta:" + Row.getCell(6).getStringCellValue());
											cuenta = this.cuentasJPA.findByCuenta(Row.getCell(6).getStringCellValue());
											if (cuenta == null) {
												cuenta = CuentasEntity.builder()
														.cuenta(Row.getCell(6).getStringCellValue())
														.alta(Row.getCell(8).getStringCellValue()).bancoE(banco)
														.empleadoC(empleado).estatus("ALTA").build();
												this.cuentasJPA.save(cuenta);
											}
										}
										BancosEntity banco = this.bancosJPA
												.findByBanco(Row.getCell(4).getStringCellValue());
										if (banco == null) {
											banco = BancosEntity.builder().banco(Row.getCell(4).getStringCellValue())
													.nombre(Row.getCell(4).getStringCellValue()).build();
											this.bancosJPA.save(banco);
										}
										System.out.println("Valida Cuenta:" + Row.getCell(3).getStringCellValue());
										cuenta = this.cuentasJPA.findByCuenta(Row.getCell(3).getStringCellValue());
										if (cuenta == null) {
											cuenta = CuentasEntity.builder().cuenta(Row.getCell(3).getStringCellValue())
													.alta(Row.getCell(5).getStringCellValue()).bancoE(banco)
													.empleadoC(empleado).estatus("ALTA").build();
											this.cuentasJPA.save(cuenta);
										}

									}
								}
							}
						}
						if (tipoCarga.equals("CPU")) {
							if (Sheet.getSheetName().equals("PUESTOS")) {
								for (int r = 0; r <= rows; r++) {
									Row = Sheet.getRow(r);
									if (Row == null) {
										break;
									} else {
										PuestosEntity puesto = null;
										System.out.println(Row.getCell(0).getStringCellValue().trim());
										puesto = this.puestosJPA
												.findByPuesto(Row.getCell(0).getStringCellValue().trim());
										if (puesto == null) {
											puesto = PuestosEntity.builder()
													.puesto(Row.getCell(0).getStringCellValue().trim()).build();
											this.puestosJPA.save(puesto);
										}
									}
								}
							}
						}
						if (tipoCarga.equals("CSE")) {
							if (Sheet.getSheetName().equals("SERVICIOS")) {
								for (int r = 0; r <= rows; r++) {
									Row = Sheet.getRow(r);
									if (Row == null) {
										break;
									} else {
										ServiciosEntity servicio = null;
										servicio = this.serviciosJPA
												.findByServicio(Row.getCell(0).getStringCellValue().trim());
										if (servicio == null) {
											servicio = ServiciosEntity.builder()
													.servicio(Row.getCell(0).getStringCellValue().trim()).build();
											this.serviciosJPA.save(servicio);
										}
									}
								}
							}
						}
						if (tipoCarga.equals("CPER")) {
							if (Sheet.getSheetName().equals("PERSEPCIONES")) {
								for (int r = 0; r <= rows; r++) {
									Row = Sheet.getRow(r);
									if (Row == null) {
										break;
									} else {
										PersepcionesEntity persepcion = null;
										String clave = "";
										try {
											clave = Row.getCell(0).getStringCellValue().trim();
										} catch (Exception err) {
											clave = NumberToTextConverter.toText(Row.getCell(0).getNumericCellValue());
										}
										persepcion = this.persepcionesJPA.findByClaveAndDescripcion(clave,
												Row.getCell(1).getStringCellValue().trim());
										if (persepcion == null) {
											persepcion = PersepcionesEntity.builder().clave(clave)
													.descripcion(Row.getCell(1).getStringCellValue().trim()).build();
											this.persepcionesJPA.save(persepcion);
										}
									}
								}
							}
						}
						if (tipoCarga.equals("CDED")) {
							if (Sheet.getSheetName().equals("DEDUCCIONES")) {
								for (int r = 0; r <= rows; r++) {
									Row = Sheet.getRow(r);
									if (Row == null) {
										break;
									} else {
										DeduccionesEntity deduccion = null;
										String clave = "";
										try {
											clave = Row.getCell(0).getStringCellValue().trim();
										} catch (Exception err) {
											clave = NumberToTextConverter.toText(Row.getCell(0).getNumericCellValue());
										}
										deduccion = this.deduccionesJPA.findByClaveAndDescripcion(clave,
												Row.getCell(1).getStringCellValue().trim());
										if (deduccion == null) {
											deduccion = DeduccionesEntity.builder().clave(clave)
													.descripcion(Row.getCell(1).getStringCellValue().trim()).build();
											this.deduccionesJPA.save(deduccion);
										}
									}
								}
							}
						}
						if (tipoCarga.equals("CQNA")) {
							if (Sheet.getSheetName().equals("QUINCENAS")) {
								for (int r = 0; r <= rows; r++) {
									Row = Sheet.getRow(r);
									if (Row == null) {
										break;
									} else {
										QuincenaCatEntity quincena = null;
										quincena = this.quincenasCatJPA
												.findByIdQNA(Row.getCell(0).getStringCellValue().trim());
										if (quincena == null) {
											quincena = QuincenaCatEntity.builder()
													.idQNA(Row.getCell(0).getStringCellValue().trim())
													.fechaInicio(new java.sql.Date(
															Row.getCell(1).getDateCellValue().getTime()))
													.fechaFin(new java.sql.Date(
															Row.getCell(2).getDateCellValue().getTime()))
													.fechaPago(new java.sql.Date(
															Row.getCell(3).getDateCellValue().getTime()))
													.fechaCheque(new java.sql.Date(
															Row.getCell(4).getDateCellValue().getTime()))
													.fechaSuspencion(new java.sql.Date(
															Row.getCell(5).getDateCellValue().getTime()))
													.build();
										} else {
											quincena.setFechaInicio(
													new java.sql.Date(Row.getCell(1).getDateCellValue().getTime()));
											quincena.setFechaFin(
													new java.sql.Date(Row.getCell(2).getDateCellValue().getTime()));
											quincena.setFechaPago(
													new java.sql.Date(Row.getCell(3).getDateCellValue().getTime()));
											quincena.setFechaCheque(
													new java.sql.Date(Row.getCell(4).getDateCellValue().getTime()));
											quincena.setFechaSuspencion(
													new java.sql.Date(Row.getCell(5).getDateCellValue().getTime()));
										}
										this.quincenasCatJPA.save(quincena);
									}
								}
							}
						}
						if (tipoCarga.equals("CPRE")) {
							Empleados emp = new Empleados();
							PersepcionesEntity per = null;
							DeduccionesEntity ded = null;
							DetallePersepcionesEntity detPer = null;
							DetalleDeduccionesEntiy detded = null;
							QuincenasEntity quin = null;
							QuincenaCatEntity quinCat = this.quincenasCatJPA.findByIdQNA(quinString);
							for (int r = 0; r <= rows; r++) {
								Row = Sheet.getRow(r);
								if (Row != null) {
									if (Row.getCell(0) != null) {
										System.out.println(Row.getCell(0).getStringCellValue());
										if (Row.getCell(0).getCellType() != CellType.BLANK) {
											if (Row.getCell(0).getCellType() == CellType.STRING) {
												try {
													Long IDEMPLEADO = Long
															.parseLong(Row.getCell(0).getStringCellValue());
													emp = this.empleadosJPA.findById(IDEMPLEADO);
													if (emp == null) {
														emp = new Empleados();
														emp.setId(IDEMPLEADO);
														emp.setNombreCompleto(Row.getCell(1).getStringCellValue());
														String[] valores = emp.getNombreCompleto().split(" ");
														emp.setApellidop(valores[0]);
														emp.setApellidom(valores[1]);
														emp.setNombre(String.join(" ",
																Arrays.copyOfRange(valores, 2, valores.length)));
														emp.setActivo(true);
														emp.setPuestosEntity(this.puestosJPA.findById(0).get());
														emp.setServicioEntity(this.serviciosJPA.findById(0).get());
														emp.isNew();
//												this.empleadosJPA.save(emp);
//												saveTransactional(emp);
														try {
															procesTransactional.saveEmpleado(emp);
														} catch (Exception err) {
															err.printStackTrace();
														}
													}
													quin = new QuincenasEntity();
												} catch (Throwable e) {
												}
												if (Row.getCell(0).getStringCellValue().contains("P")) {
													String valor = Row.getCell(0).getStringCellValue();
													if (valor.contains("P 01")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("01");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 01") + 4,
																		valor.indexOf("P 01") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 02")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("02");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 02") + 4,
																		valor.indexOf("P 02") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 04")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("04");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 04") + 4,
																		valor.indexOf("P 04") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 05")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("05");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 05") + 4,
																		valor.indexOf("P 05") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 06")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("06");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 06") + 4,
																		valor.indexOf("P 06") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
														quin.setQuinquenio(true);
													}
													if (valor.contains("P 07")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("07");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 07") + 4,
																		valor.indexOf("P 07") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 08")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("08");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 08") + 4,
																		valor.indexOf("P 08") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 10")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("10");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 10") + 4,
																		valor.indexOf("P 10") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P B2")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("B2");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P B2") + 4,
																		valor.indexOf("P B2") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 33")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("33");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 33") + 4,
																		valor.indexOf("P 33") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 35")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("35");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 35") + 4,
																		valor.indexOf("P 35") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 48")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("48");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 48") + 4,
																		valor.indexOf("P 48") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 03")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("03");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 03") + 4,
																		valor.indexOf("P 03") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 09")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClaveAndDescripcion("09",
																"Importe de Horas Extras Dobles");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 09") + 4,
																		valor.indexOf("P 09") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 11")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("11");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 11") + 4,
																		valor.indexOf("P 11") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 12")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("12");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 12") + 4,
																		valor.indexOf("P 12") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 13")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("13");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 13") + 4,
																		valor.indexOf("P 13") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 14")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClaveAndDescripcion("14",
																"Domingo Trabajado Gravable");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 14") + 4,
																		valor.indexOf("P 14") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 15")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("15");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 15") + 4,
																		valor.indexOf("P 15") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 16")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("16");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 16") + 4,
																		valor.indexOf("P 16") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 17")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("17");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 17") + 4,
																		valor.indexOf("P 17") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 18")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClaveAndDescripcion("18",
																"Prima Vacacional");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 18") + 4,
																		valor.indexOf("P 18") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 19")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("19");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 19") + 4,
																		valor.indexOf("P 19") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 20")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("20");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 20") + 4,
																		valor.indexOf("P 20") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 21")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("21");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 21") + 4,
																		valor.indexOf("P 21") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 22")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("22");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 22") + 4,
																		valor.indexOf("P 22") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 23")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("23");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 23") + 4,
																		valor.indexOf("P 23") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 24")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("24");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 24") + 4,
																		valor.indexOf("P 24") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 25")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("25");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 25") + 4,
																		valor.indexOf("P 25") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 26")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("26");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 26") + 4,
																		valor.indexOf("P 26") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 27")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("27");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 27") + 4,
																		valor.indexOf("P 27") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 28")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("28");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 28") + 4,
																		valor.indexOf("P 28") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 29")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("29");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 29") + 4,
																		valor.indexOf("P 29") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 30")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("30");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 30") + 4,
																		valor.indexOf("P 30") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 31")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("31");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 31") + 4,
																		valor.indexOf("P 31") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 32")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("32");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 32") + 4,
																		valor.indexOf("P 32") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 34")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("34");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 34") + 4,
																		valor.indexOf("P 34") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 36")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("36");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 36") + 4,
																		valor.indexOf("P 36") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 37")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("37");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 37") + 4,
																		valor.indexOf("P 37") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 38")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("38");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 38") + 4,
																		valor.indexOf("P 38") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 39")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("39");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 39") + 4,
																		valor.indexOf("P 39") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 40")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("40");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 40") + 4,
																		valor.indexOf("P 40") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 41")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("41");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 41") + 4,
																		valor.indexOf("P 41") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 42")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("42");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 42") + 4,
																		valor.indexOf("P 42") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 43")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("43");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 43") + 4,
																		valor.indexOf("P 43") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 44")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("44");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 44") + 4,
																		valor.indexOf("P 44") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 45")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("45");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 45") + 4,
																		valor.indexOf("P 45") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 46")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("46");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 46") + 4,
																		valor.indexOf("P 46") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 47")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("47");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 47") + 4,
																		valor.indexOf("P 47") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 49")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("49");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 49") + 4,
																		valor.indexOf("P 49") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 99")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("99");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 99") + 4,
																		valor.indexOf("P 9") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P AC")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("AC");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P AC") + 4,
																		valor.indexOf("P AC") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P AD")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("AD");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P AD") + 4,
																		valor.indexOf("P AD") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P AV")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("AV");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P AV") + 4,
																		valor.indexOf("P AV") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P B3")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("B3");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P B3") + 4,
																		valor.indexOf("P B3") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P B4")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("B4");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P B4") + 4,
																		valor.indexOf("P B4") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P B5")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("B5");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P B5") + 4,
																		valor.indexOf("P B5") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P B7")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("B7");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P B7") + 4,
																		valor.indexOf("P B7") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P B8")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("B8");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P B8") + 4,
																		valor.indexOf("P B8") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P C2")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("C2");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P C2") + 4,
																		valor.indexOf("P C2") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P C3")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("C3");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P C3") + 4,
																		valor.indexOf("P C3") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P C4")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClaveAndDescripcion("C4",
																"Cobro Puesto Anterior");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P C4") + 4,
																		valor.indexOf("P C4") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P C5")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("C5");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P C5") + 4,
																		valor.indexOf("P C5") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P C6")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("C6");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P C6") + 4,
																		valor.indexOf("P C6") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P C7")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("C7");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P C7") + 4,
																		valor.indexOf("P C7") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P C8")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("C8");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P C8") + 4,
																		valor.indexOf("P C8") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P C9")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("C9");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P C9") + 4,
																		valor.indexOf("P C9") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P CM")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("CM");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P CM") + 4,
																		valor.indexOf("P CM") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P CV")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("CV");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P CV") + 4,
																		valor.indexOf("P CV") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P E2")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("E2");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P E2") + 4,
																		valor.indexOf("P E2") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P F1")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("F1");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P F1") + 4,
																		valor.indexOf("P F1") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P F2")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("F2");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P F2") + 4,
																		valor.indexOf("P F2") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P F3")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("F3");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P F3") + 4,
																		valor.indexOf("P F3") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P F4")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("F4");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P F4") + 4,
																		valor.indexOf("P F4") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P F5")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("F5");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P F5") + 4,
																		valor.indexOf("P F5") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P F6")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("F6");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P F6") + 4,
																		valor.indexOf("P F6") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P JM")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("JM");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P JM") + 4,
																		valor.indexOf("P JM") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P PI")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("PI");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P PI") + 4,
																		valor.indexOf("P PI") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P PV")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("PV");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P PV") + 4,
																		valor.indexOf("P PV") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P RE")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("RE");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P RE") + 4,
																		valor.indexOf("P RE") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P RQ")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("RQ");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P RQ") + 4,
																		valor.indexOf("P RQ") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P SS")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("SS");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P SS") + 4,
																		valor.indexOf("P SS") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}

												}
												if (Row.getCell(0).getStringCellValue().contains("Fecha de Revisión")
														&& Row.getCell(7) != null) {
													emp.setPlaza(NumberToTextConverter
															.toText(Row.getCell(4).getNumericCellValue()));
													Date fecha = DateUtil
															.getJavaDate(Row.getCell(5).getNumericCellValue());
													emp.setFechaIngreso(fecha);
													emp.setClaveP(Row.getCell(7).getStringCellValue());
													this.empleadosJPA.save(emp);
												}

												if (Row.getCell(0).getStringCellValue().contains("Total")) {
													quin.setSueldoPre(
															BigDecimal.valueOf(Row.getCell(5).getNumericCellValue())
																	.setScale(2, RoundingMode.HALF_UP));
													quin.setFolioPre(Row.getCell(7).getStringCellValue());
												}
											}
											if (quin != null && quin.getSueldoPre() != null) {
												ArrayList<BigDecimal> sumSueldoBase = new ArrayList<BigDecimal>();
												ArrayList<BigDecimal> sumSueldoQN = new ArrayList<BigDecimal>();
												List<DetallePersepcionesEntity> detper = this.detallePerJPA
														.findByEmpleadoPerAndQuincenaCatDP(emp, quinCat);
												for (DetallePersepcionesEntity d : detper) {
													if (d.getPersepciones().getClave().equals("01")) {
														sumSueldoBase.add(d.getImporte());
														sumSueldoQN.add(d.getImporte());
													}
													if (d.getPersepciones().getClave().equals("04"))
														sumSueldoBase.add(d.getImporte());
													if (d.getPersepciones().getClave().equals("05"))
														sumSueldoBase.add(d.getImporte());
													if (d.getPersepciones().getClave().equals("06"))
														sumSueldoBase.add(d.getImporte());
													if (d.getPersepciones().getClave().equals("07"))
														sumSueldoBase.add(d.getImporte());
													if (d.getPersepciones().getClave().equals("08"))
														sumSueldoBase.add(d.getImporte());
													if (d.getPersepciones().getClave().equals("B2"))
														sumSueldoBase.add(d.getImporte());
													if (d.getPersepciones().getClave().equals("10"))
														sumSueldoQN.add(d.getImporte());

												}
												quin.setSueldoBase(sumSueldoBase.stream().filter(Objects::nonNull)
														.reduce(BigDecimal.ZERO, BigDecimal::add)
														.multiply(BigDecimal.valueOf(2.00))
														.setScale(2, RoundingMode.HALF_UP));

												List<DetalleDeduccionesEntiy> detdedu = this.detalleDedJPA
														.findByEmpleadoDDAndQuincenaCatDD(emp, quinCat);
												for (DetalleDeduccionesEntiy d : detdedu) {
													if (d.getDeducciones().getClave().equals("S7"))
														sumSueldoQN.add(d.getImporte());
													if (d.getDeducciones().getClave().equals("S8"))
														sumSueldoQN.add(d.getImporte());
													if (d.getDeducciones().getClave().equals("4S"))
														sumSueldoQN.add(d.getImporte());
												}
												quin.setSalarioQN(sumSueldoQN.stream().filter(Objects::nonNull)
														.reduce(BigDecimal.ZERO, BigDecimal::add)
														.setScale(2, RoundingMode.HALF_UP));
												quin.setSalarioMen(
														quin.getSalarioQN().multiply(BigDecimal.valueOf(2.00))
																.setScale(2, RoundingMode.HALF_UP));
												quin.setSalarioAn(
														quin.getSalarioQN().multiply(BigDecimal.valueOf(24.00))
																.setScale(2, RoundingMode.HALF_UP));
												quin.setFechaRegistro(new Date());
												List<Empleados> lempleados = new ArrayList<>();
												lempleados.add(emp);
												quin.setEmpleadoQN(lempleados);
												Set<QuincenaCatEntity> lquiCat = new HashSet<>();
												lquiCat.add(quinCat);
												quin.setQuinCat(lquiCat);
												quin.setTipoPago("TEMPORAL");
												quincenaJPA.save(quin);
												quin = null;
											}
										}
									}
									if (Row.getCell(5) != null && Row.getCell(5).getCellType() == CellType.STRING) {
										if (Row.getCell(5).getStringCellValue().contains("D")) {
											String valor = Row.getCell(5).getStringCellValue();
											System.out.println(valor);
											if (valor.contains("D 53")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClaveAndDescripcion("53",
														"Impuesto sobre la Renta");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 53") + 4,
																		valor.indexOf("D 53") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 50")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("50");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 50") + 4,
																		valor.indexOf("D 50") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D S7")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("S7");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D S7") + 4,
																		valor.indexOf("D S7") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D D2")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("D2");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D D2") + 4,
																		valor.indexOf("D D2") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D S8")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("S8");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D S8") + 4,
																		valor.indexOf("D S8") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 4S")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("4S");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 4S") + 4,
																		valor.indexOf("D 4S") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 60")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("60");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 60") + 4,
																		valor.indexOf("D 60") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 62")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("62");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 62") + 4,
																		valor.indexOf("D 62") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 65")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("65");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 65") + 4,
																		valor.indexOf("D 65") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 66")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("66");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 66") + 4,
																		valor.indexOf("D 66") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 86")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("86");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 86") + 4,
																		valor.indexOf("D 86") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D S9")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("S9");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D S9") + 4,
																		valor.indexOf("D S9") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 1S")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("1S");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 1S") + 4,
																		valor.indexOf("D 1S") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D CF")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("CF");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D CF") + 4,
																		valor.indexOf("D CF") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 51")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("51");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 51") + 4,
																		valor.indexOf("D 51") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 52")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("52");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 52") + 4,
																		valor.indexOf("D 52") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 54")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("54");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 54") + 4,
																		valor.indexOf("D 54") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 55")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("55");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 55") + 4,
																		valor.indexOf("D 55") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 56")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("56");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 56") + 4,
																		valor.indexOf("D 56") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 57")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("57");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 57") + 4,
																		valor.indexOf("D 57") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 58")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("58");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 58") + 4,
																		valor.indexOf("D 58") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 59")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("59");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 59") + 4,
																		valor.indexOf("D 59") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 61")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("61");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 61") + 4,
																		valor.indexOf("D 61") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 63")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("63");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 63") + 4,
																		valor.indexOf("D 63") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 64")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("64");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 64") + 4,
																		valor.indexOf("D 64") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 67")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("67");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 67") + 4,
																		valor.indexOf("D 67") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 69")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("69");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 69") + 4,
																		valor.indexOf("D 69") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 70")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("70");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 70") + 4,
																		valor.indexOf("D 70") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 71")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("71");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 71") + 4,
																		valor.indexOf("D 71") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 72")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("72");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 72") + 4,
																		valor.indexOf("D 72") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 73")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("73");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 73") + 4,
																		valor.indexOf("D 73") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 75")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("75");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 75") + 4,
																		valor.indexOf("D 75") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 76")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("76");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 76") + 4,
																		valor.indexOf("D 76") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 77")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("77");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 77") + 4,
																		valor.indexOf("D 77") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 78")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("78");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 78") + 4,
																		valor.indexOf("D 78") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 79")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("79");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 79") + 4,
																		valor.indexOf("D 79") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 7S")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("7S");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 7S") + 4,
																		valor.indexOf("D 7S") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 81")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("81");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 81") + 4,
																		valor.indexOf("D 81") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 83")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("83");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 83") + 4,
																		valor.indexOf("D 83") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 85")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("85");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 85") + 4,
																		valor.indexOf("D 85") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 87")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("87");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 87") + 4,
																		valor.indexOf("D 87") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 88")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("88");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 88") + 4,
																		valor.indexOf("D 88") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 89")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("89");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 89") + 4,
																		valor.indexOf("D 89") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 90")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("90");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 90") + 4,
																		valor.indexOf("D 90") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 92")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("92");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 92") + 4,
																		valor.indexOf("D 92") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 93")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("93");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 93") + 4,
																		valor.indexOf("D 93") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 94")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("94");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 94") + 4,
																		valor.indexOf("D 94") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 95")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("95");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 95") + 4,
																		valor.indexOf("D 95") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 96")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("96");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 96") + 4,
																		valor.indexOf("D 96") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 97")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("97");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 97") + 4,
																		valor.indexOf("D 97") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 98")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("98");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 98") + 4,
																		valor.indexOf("D 98") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D AE")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("AE");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D AE") + 4,
																		valor.indexOf("D AE") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D AI")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("AI");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D AI") + 4,
																		valor.indexOf("D AI") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D AN")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("AN");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D AN") + 4,
																		valor.indexOf("D AN") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D AR")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("AR");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D AR") + 4,
																		valor.indexOf("D AR") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D CP")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("CP");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D CP") + 4,
																		valor.indexOf("D CP") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D CS")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("CS");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D CS") + 4,
																		valor.indexOf("D CS") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D D1")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("D1");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D D1") + 4,
																		valor.indexOf("D D1") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D D3")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("D3");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D D3") + 4,
																		valor.indexOf("D D3") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D D5")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("D5");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D D5") + 4,
																		valor.indexOf("D D5") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D ET")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("ET");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D ET") + 4,
																		valor.indexOf("D ET") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D FB")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("FB");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D FB") + 4,
																		valor.indexOf("D FB") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D GM")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("GM");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D GM") + 4,
																		valor.indexOf("D GM") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D ID")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("ID");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D ID") + 4,
																		valor.indexOf("D ID") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D IS")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("IS");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D IS") + 4,
																		valor.indexOf("D IS") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D MT")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("MT");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D MT") + 4,
																		valor.indexOf("D MT") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D NF")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("NF");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D NF") + 4,
																		valor.indexOf("D NF") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D PF")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("PF");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D PF") + 4,
																		valor.indexOf("D PF") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D PP")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("PP");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D PP") + 4,
																		valor.indexOf("D PP") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D PS")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("PS");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D PS") + 4,
																		valor.indexOf("D PS") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D PU")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("PU");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D PU") + 4,
																		valor.indexOf("D PU") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D QA")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("QA");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D QA") + 4,
																		valor.indexOf("D QA") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D RF")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("RF");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D RF") + 4,
																		valor.indexOf("D RF") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D RM")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("RM");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D RM") + 4,
																		valor.indexOf("D RM") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D SA")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("SA");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D SA") + 4,
																		valor.indexOf("D SA") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D SB")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("SB");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D SB") + 4,
																		valor.indexOf("D SB") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D SD")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("SD");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D SD") + 4,
																		valor.indexOf("D SD") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D SH")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("SH");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D SH") + 4,
																		valor.indexOf("D SH") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D SI")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("SI");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D SI") + 4,
																		valor.indexOf("D SI") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D SN")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("SN");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D SN") + 4,
																		valor.indexOf("D SN") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D SR")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("SR");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D SR") + 4,
																		valor.indexOf("D SR") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D ST")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("ST");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D ST") + 4,
																		valor.indexOf("D ST") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D SU")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("SU");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D SU") + 4,
																		valor.indexOf("D SU") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D VM")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("VM");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D VM") + 4,
																		valor.indexOf("D VM") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
										}
									}
								}
							}
						}
						if (tipoCarga.equals("CFALTANTES")) {
							Empleados emp = new Empleados();
							PersepcionesEntity per = null;
							DeduccionesEntity ded = null;
							DetallePersepcionesEntity detPer = null;
							DetalleDeduccionesEntiy detded = null;
							QuincenasEntity quin = null;
							QuincenaCatEntity quinCat = this.quincenasCatJPA.findByIdQNA(quinString);
							for (int r = 0; r <= rows; r++) {
								Row = Sheet.getRow(r);
								if (Row != null) {
									if (Row.getCell(0) != null) {
										System.out.println(Row.getCell(0).getStringCellValue());
										if (Row.getCell(0).getCellType() != CellType.BLANK) {
											if (Row.getCell(0).getCellType() == CellType.STRING) {
												try {
													Long IDEMPLEADO = Long
															.parseLong(Row.getCell(0).getStringCellValue());
													emp = this.empleadosJPA.findById(IDEMPLEADO);
													if (emp == null) {
														emp = new Empleados();
														emp.setId(IDEMPLEADO);
														emp.setNombreCompleto(Row.getCell(1).getStringCellValue());
														String[] valores = emp.getNombreCompleto().split(" ");
														emp.setApellidop(valores[0]);
														emp.setApellidom(valores[1]);
														emp.setNombre(String.join(" ",
																Arrays.copyOfRange(valores, 2, valores.length)));
														emp.setActivo(true);
														emp.setPuestosEntity(this.puestosJPA.findById(0).get());
														emp.setServicioEntity(this.serviciosJPA.findById(0).get());
														emp.isNew();
//												this.empleadosJPA.save(emp);
//												saveTransactional(emp);
														try {
															procesTransactional.saveEmpleado(emp);
														} catch (Exception err) {
															err.printStackTrace();
														}
													}
													quin = new QuincenasEntity();
												} catch (Throwable e) {
												}
												if (Row.getCell(0).getStringCellValue().contains("P")) {
													String valor = Row.getCell(0).getStringCellValue();
													if (valor.contains("P 03")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("03");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 03") + 4,
																		valor.indexOf("P 03") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 09")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClaveAndDescripcion("09",
																"Importe de Horas Extras Dobles");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 09") + 4,
																		valor.indexOf("P 09") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 11")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("11");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 11") + 4,
																		valor.indexOf("P 11") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 12")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("12");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 12") + 4,
																		valor.indexOf("P 12") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 13")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("13");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 13") + 4,
																		valor.indexOf("P 13") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 14")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClaveAndDescripcion("14",
																"Domingo Trabajado Gravable");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 14") + 4,
																		valor.indexOf("P 14") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 15")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("15");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 15") + 4,
																		valor.indexOf("P 15") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 16")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("16");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 16") + 4,
																		valor.indexOf("P 16") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 17")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("17");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 17") + 4,
																		valor.indexOf("P 17") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 18")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClaveAndDescripcion("18",
																"Prima Vacacional");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 18") + 4,
																		valor.indexOf("P 18") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 19")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("19");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 19") + 4,
																		valor.indexOf("P 19") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 20")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("20");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 20") + 4,
																		valor.indexOf("P 20") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 21")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("21");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 21") + 4,
																		valor.indexOf("P 21") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 22")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("22");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 22") + 4,
																		valor.indexOf("P 22") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 23")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("23");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 23") + 4,
																		valor.indexOf("P 23") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 24")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("24");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 24") + 4,
																		valor.indexOf("P 24") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 25")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("25");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 25") + 4,
																		valor.indexOf("P 25") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 26")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("26");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 26") + 4,
																		valor.indexOf("P 26") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 27")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("27");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 27") + 4,
																		valor.indexOf("P 27") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 28")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("28");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 28") + 4,
																		valor.indexOf("P 28") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 29")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("29");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 29") + 4,
																		valor.indexOf("P 29") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 30")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("30");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 30") + 4,
																		valor.indexOf("P 30") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 31")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("31");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 31") + 4,
																		valor.indexOf("P 31") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 32")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("32");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 32") + 4,
																		valor.indexOf("P 32") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 34")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("34");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 34") + 4,
																		valor.indexOf("P 34") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 36")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("36");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 36") + 4,
																		valor.indexOf("P 36") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 37")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("37");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 37") + 4,
																		valor.indexOf("P 37") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 38")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("38");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 38") + 4,
																		valor.indexOf("P 38") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 39")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("39");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 39") + 4,
																		valor.indexOf("P 39") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 40")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("40");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 40") + 4,
																		valor.indexOf("P 40") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 41")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("41");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 41") + 4,
																		valor.indexOf("P 41") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 42")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("42");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 42") + 4,
																		valor.indexOf("P 42") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 43")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("43");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 43") + 4,
																		valor.indexOf("P 43") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 44")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("44");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 44") + 4,
																		valor.indexOf("P 44") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 45")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("45");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 45") + 4,
																		valor.indexOf("P 45") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 46")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("46");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 46") + 4,
																		valor.indexOf("P 46") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 47")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("47");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 47") + 4,
																		valor.indexOf("P 47") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 49")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("49");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 49") + 4,
																		valor.indexOf("P 49") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P 99")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("99");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P 99") + 4,
																		valor.indexOf("P 9") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P AC")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("AC");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P AC") + 4,
																		valor.indexOf("P AC") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P AD")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("AD");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P AD") + 4,
																		valor.indexOf("P AD") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P AV")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("AV");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P AV") + 4,
																		valor.indexOf("P AV") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P B3")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("B3");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P B3") + 4,
																		valor.indexOf("P B3") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P B4")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("B4");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P B4") + 4,
																		valor.indexOf("P B4") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P B5")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("B5");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P B5") + 4,
																		valor.indexOf("P B5") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P B7")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("B7");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P B7") + 4,
																		valor.indexOf("P B7") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P B8")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("B8");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P B8") + 4,
																		valor.indexOf("P B8") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P C2")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("C2");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P C2") + 4,
																		valor.indexOf("P C2") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P C3")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("C3");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P C3") + 4,
																		valor.indexOf("P C3") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P C4")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClaveAndDescripcion("C4",
																"Cobro Puesto Anterior");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P C4") + 4,
																		valor.indexOf("P C4") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P C5")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("C5");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P C5") + 4,
																		valor.indexOf("P C5") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P C6")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("C6");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P C6") + 4,
																		valor.indexOf("P C6") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P C7")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("C7");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P C7") + 4,
																		valor.indexOf("P C7") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P C8")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("C8");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P C8") + 4,
																		valor.indexOf("P C8") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P C9")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("C9");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P C9") + 4,
																		valor.indexOf("P C9") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P CM")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("CM");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P CM") + 4,
																		valor.indexOf("P CM") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P CV")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("CV");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P CV") + 4,
																		valor.indexOf("P CV") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P E2")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("E2");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P E2") + 4,
																		valor.indexOf("P E2") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P F1")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("F1");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P F1") + 4,
																		valor.indexOf("P F1") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P F2")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("F2");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P F2") + 4,
																		valor.indexOf("P F2") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P F3")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("F3");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P F3") + 4,
																		valor.indexOf("P F3") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P F4")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("F4");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P F4") + 4,
																		valor.indexOf("P F4") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P F5")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("F5");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P F5") + 4,
																		valor.indexOf("P F5") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P F6")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("F6");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P F6") + 4,
																		valor.indexOf("P F6") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P JM")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("JM");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P JM") + 4,
																		valor.indexOf("P JM") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P PI")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("PI");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P PI") + 4,
																		valor.indexOf("P PI") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P PV")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("PV");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P PV") + 4,
																		valor.indexOf("P PV") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P RE")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("RE");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P RE") + 4,
																		valor.indexOf("P RE") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P RQ")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("RQ");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P RQ") + 4,
																		valor.indexOf("P RQ") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
													if (valor.contains("P SS")) {
														detPer = new DetallePersepcionesEntity();
														per = new PersepcionesEntity();
														per = this.persepcionesJPA.findByClave("SS");
														detPer.setPersepciones(per);
														detPer.setImporte(new BigDecimal(valor
																.substring(valor.indexOf("P SS") + 4,
																		valor.indexOf("P SS") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
														detPer.setQuincenaCatDP(quinCat);
														detPer.setEmpleadoPer(emp);
														this.detallePerJPA.save(detPer);
													}
												}

												if (Row.getCell(0).getStringCellValue().contains("Total")) {
													quin.setSueldoPre(
															BigDecimal.valueOf(Row.getCell(5).getNumericCellValue())
																	.setScale(2, RoundingMode.HALF_UP));
													quin.setFolioPre(Row.getCell(7).getStringCellValue());
												}
											}
											if (quin != null && quin.getSueldoPre() != null) {
												QuincenasEntity quincenaDB = this.quincenaJPA
														.findByQuinCatAndEmpleadoQN_Id(quinCat, emp.getId());
												if (quincenaDB != null) {
													quincenaDB.setQuinquenio(quin.isQuinquenio());
													this.quincenaJPA.save(quincenaDB);
												}
//												List<Empleados> lempleados = new ArrayList<>();
//												lempleados.add(emp);
//												quin.setEmpleadoQN(lempleados);
//												Set<QuincenaCatEntity> lquiCat = new HashSet<>();
//												lquiCat.add(quinCat);
//												quin.setQuinCat(lquiCat);
//												quincenaJPA.save(quin);
												quin = null;
											}
										}
									}
									if (Row.getCell(5) != null && Row.getCell(5).getCellType() == CellType.STRING) {
										if (Row.getCell(5).getStringCellValue().contains("D")) {
											String valor = Row.getCell(5).getStringCellValue();
											System.out.println(valor);
											if (valor.contains("D 51")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("51");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 51") + 4,
																		valor.indexOf("D 51") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 52")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("52");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 52") + 4,
																		valor.indexOf("D 52") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 54")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("54");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 54") + 4,
																		valor.indexOf("D 54") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 55")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("55");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 55") + 4,
																		valor.indexOf("D 55") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 56")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("56");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 56") + 4,
																		valor.indexOf("D 56") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 57")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("57");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 57") + 4,
																		valor.indexOf("D 57") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 58")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("58");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 58") + 4,
																		valor.indexOf("D 58") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 59")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("59");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 59") + 4,
																		valor.indexOf("D 59") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 61")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("61");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 61") + 4,
																		valor.indexOf("D 61") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 63")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("63");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 63") + 4,
																		valor.indexOf("D 63") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 64")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("64");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 64") + 4,
																		valor.indexOf("D 64") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 67")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("67");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 67") + 4,
																		valor.indexOf("D 67") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 69")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("69");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 69") + 4,
																		valor.indexOf("D 69") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 70")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("70");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 70") + 4,
																		valor.indexOf("D 70") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 71")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("71");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 71") + 4,
																		valor.indexOf("D 71") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 72")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("72");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 72") + 4,
																		valor.indexOf("D 72") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 73")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("73");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 73") + 4,
																		valor.indexOf("D 73") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 75")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("75");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 75") + 4,
																		valor.indexOf("D 75") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 76")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("76");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 76") + 4,
																		valor.indexOf("D 76") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 77")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("77");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 77") + 4,
																		valor.indexOf("D 77") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 78")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("78");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 78") + 4,
																		valor.indexOf("D 78") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 79")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("79");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 79") + 4,
																		valor.indexOf("D 79") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 7S")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("7S");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 7S") + 4,
																		valor.indexOf("D 7S") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 81")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("81");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 81") + 4,
																		valor.indexOf("D 81") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 83")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("83");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 83") + 4,
																		valor.indexOf("D 83") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 85")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("85");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 85") + 4,
																		valor.indexOf("D 85") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 87")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("87");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 87") + 4,
																		valor.indexOf("D 87") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 88")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("88");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 88") + 4,
																		valor.indexOf("D 88") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 89")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("89");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 89") + 4,
																		valor.indexOf("D 89") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 90")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("90");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 90") + 4,
																		valor.indexOf("D 90") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 92")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("92");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 92") + 4,
																		valor.indexOf("D 92") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 93")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("93");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 93") + 4,
																		valor.indexOf("D 93") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 94")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("94");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 94") + 4,
																		valor.indexOf("D 94") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 95")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("95");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 95") + 4,
																		valor.indexOf("D 95") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 96")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("96");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 96") + 4,
																		valor.indexOf("D 96") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 97")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("97");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 97") + 4,
																		valor.indexOf("D 97") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D 98")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("98");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D 98") + 4,
																		valor.indexOf("D 98") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D AE")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("AE");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D AE") + 4,
																		valor.indexOf("D AE") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D AI")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("AI");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D AI") + 4,
																		valor.indexOf("D AI") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D AN")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("AN");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D AN") + 4,
																		valor.indexOf("D AN") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D AR")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("AR");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D AR") + 4,
																		valor.indexOf("D AR") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D CP")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("CP");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D CP") + 4,
																		valor.indexOf("D CP") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D CS")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("CS");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D CS") + 4,
																		valor.indexOf("D CS") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D D1")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("D1");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D D1") + 4,
																		valor.indexOf("D D1") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D D3")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("D3");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D D3") + 4,
																		valor.indexOf("D D3") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D D5")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("D5");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D D5") + 4,
																		valor.indexOf("D D5") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D ET")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("ET");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D ET") + 4,
																		valor.indexOf("D ET") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D FB")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("FB");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D FB") + 4,
																		valor.indexOf("D FB") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D GM")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("GM");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D GM") + 4,
																		valor.indexOf("D GM") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D ID")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("ID");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D ID") + 4,
																		valor.indexOf("D ID") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D IS")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("IS");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D IS") + 4,
																		valor.indexOf("D IS") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D MT")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("MT");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D MT") + 4,
																		valor.indexOf("D MT") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D NF")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("NF");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D NF") + 4,
																		valor.indexOf("D NF") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D PF")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("PF");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D PF") + 4,
																		valor.indexOf("D PF") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D PP")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("PP");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D PP") + 4,
																		valor.indexOf("D PP") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D PS")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("PS");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D PS") + 4,
																		valor.indexOf("D PS") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D PU")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("PU");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D PU") + 4,
																		valor.indexOf("D PU") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D QA")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("QA");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D QA") + 4,
																		valor.indexOf("D QA") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D RF")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("RF");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D RF") + 4,
																		valor.indexOf("D RF") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D RM")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("RM");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D RM") + 4,
																		valor.indexOf("D RM") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D SA")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("SA");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D SA") + 4,
																		valor.indexOf("D SA") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D SB")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("SB");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D SB") + 4,
																		valor.indexOf("D SB") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D SD")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("SD");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D SD") + 4,
																		valor.indexOf("D SD") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D SH")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("SH");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D SH") + 4,
																		valor.indexOf("D SH") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D SI")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("SI");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D SI") + 4,
																		valor.indexOf("D SI") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D SN")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("SN");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D SN") + 4,
																		valor.indexOf("D SN") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D SR")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("SR");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D SR") + 4,
																		valor.indexOf("D SR") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D ST")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("ST");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D ST") + 4,
																		valor.indexOf("D ST") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D SU")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("SU");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D SU") + 4,
																		valor.indexOf("D SU") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
											if (valor.contains("D VM")) {
												detded = new DetalleDeduccionesEntiy();
												ded = new DeduccionesEntity();
												ded = this.deduccionesJPA.findByClave("VM");
												detded.setImporte(
														new BigDecimal(valor
																.substring(valor.indexOf("D VM") + 4,
																		valor.indexOf("D VM") + 16)
																.trim().replace(",", ""))
																.setScale(2, RoundingMode.HALF_UP));
												detded.setDeducciones(ded);
												detded.setEmpleadoDD(emp);
												detded.setQuincenaCatDD(quinCat);
												this.detalleDedJPA.save(detded);
											}
										}
									}
								}
							}
						}
						if (tipoCarga.equals("CNOM")) {
							QuincenaCatEntity quinCat = this.quincenasCatJPA.findByIdQNA(quinString);
							Empleados emp;
							for (int r = 1; r <= rows; r++) {
								Row = Sheet.getRow(r);
								if (Row != null) {
									if (Row.getCell(0) != null) {
										if (Row.getCell(0).getCellType() != CellType.BLANK) {
											try {
												System.out.println((long) Row.getCell(0).getNumericCellValue());
												Long IDEMPLEADO = (long) Row.getCell(0).getNumericCellValue();
												emp = this.empleadosJPA.findById(IDEMPLEADO);
												if (emp != null) {
													QuincenasEntity quin = this.quincenaJPA
															.findByQuinCatAndEmpleadoQN_Id(quinCat, emp.getId());
													if (quin != null) {
														quin.setSueldoNeto(
																Row.getCell(4).getCellType() == CellType.NUMERIC
																		? new BigDecimal(
																				Row.getCell(4).getNumericCellValue())
																				.setScale(2, RoundingMode.HALF_UP)
																		: new BigDecimal(
																				Row.getCell(4).getStringCellValue())
																				.setScale(2, RoundingMode.HALF_UP));
														quin.setTipoPago(Row.getCell(5).getStringCellValue());
														quin.setFolioQuin(Row.getCell(6).getStringCellValue());

													} else if (quinCat.getIdQNA().contains("R")
															|| quinCat.getIdQNA().contains("AGN")) {
														Set<QuincenaCatEntity> lQuinCat = new HashSet<>();
														lQuinCat.add(quinCat);
														List<Empleados> lEmpleados = new ArrayList<Empleados>();
														lEmpleados.add(emp);
														quin = QuincenasEntity.builder().quinCat(lQuinCat)
																.empleadoQN(lEmpleados)
																.sueldoNeto(
																		Row.getCell(4).getCellType() == CellType.NUMERIC
																				? new BigDecimal(Row.getCell(4)
																						.getNumericCellValue())
																						.setScale(2,
																								RoundingMode.HALF_UP)
																				: new BigDecimal(Row.getCell(4)
																						.getStringCellValue())
																						.setScale(2,
																								RoundingMode.HALF_UP))
																.tipoPago(Row.getCell(5).getStringCellValue())
																.folioQuin(Row.getCell(6).getStringCellValue()).build();
													}
													this.quincenaJPA.save(quin);
												}
//											if(emp==null)
//											{
//												emp = new Empleados();
//												emp.setId(IDEMPLEADO);
//												emp.setNombreCompleto(Row.getCell(1).getStringCellValue());
//												String[] valores = emp.getNombreCompleto().split(" ");
//												emp.setApellidop(valores[0]);
//												emp.setApellidom(valores[1]);
//												emp.setNombre(String.join(" ",
//														Arrays.copyOfRange(valores, 2, valores.length)));
//												emp.setActivo(true);
//												emp.setPuestosEntity(this.puestosJPA.findById(0).get());
//												emp.setServicioEntity(this.serviciosJPA.findById(0).get());
//												emp.isNew();
//												try {
//													procesTransactional.saveEmpleado(emp);
//												} catch (Exception err) {
//													err.printStackTrace();
//												}
//											}
											} catch (Exception err) {
												err.printStackTrace();
											}
										}
									}
								}
							}
						}
						if (tipoCarga.equals("CEM")) {
							Empleados emp;
							PuestosEntity puesto;
							ServiciosEntity servi;
//							TurnosEntity turno = new TurnosEntity();
							BancosEntity banco = new BancosEntity();
							CuentasEntity cuenta = new CuentasEntity();
							DomiciliosEntity domi = new DomiciliosEntity();
							SINAVIDEntity sinavid = new SINAVIDEntity();
							for (int r = 2; r <= rows; r++) {
								Row = Sheet.getRow(r);
								if (Row != null) {
									if (Row.getCell(2) != null) {
										if (Row.getCell(2).getCellType() != CellType.BLANK) {
											try {
												System.out.println((long) Row.getCell(2).getNumericCellValue());
												Long IDEMPLEADO = (long) Row.getCell(2).getNumericCellValue();
												emp = this.empleadosJPA.findById(IDEMPLEADO);
												if (emp == null) {
													emp = new Empleados();
													emp.setId(IDEMPLEADO);
													emp.setNombreCompleto(Row.getCell(7).getStringCellValue());
													String[] valores = emp.getNombreCompleto().split(" ");
													emp.setApellidop(valores[0]);
													emp.setApellidom(valores[1]);
													emp.setNombre(String.join(" ",
															Arrays.copyOfRange(valores, 2, valores.length)));
													emp.setActivo(true);
													emp.setPuestosEntity(this.puestosJPA.findById(0).get());
													emp.setServicioEntity(this.serviciosJPA.findById(0).get());
													emp.isNew();
													try {
														procesTransactional.saveEmpleado(emp);
													} catch (Exception err) {
														err.printStackTrace();
													}
												}
												if (Row.getCell(9).getCellType() == CellType.NUMERIC) {
													Date fecha = DateUtil
															.getJavaDate(Row.getCell(9).getNumericCellValue());
													emp.setFechaIngresoH(fecha);
												}
												emp.setTipoContrato(Row.getCell(15).getStringCellValue());
												emp.setCurp(Row.getCell(21).getStringCellValue());
												emp.setRfc(Row.getCell(22).getStringCellValue());
												emp.setTelefono(Row.getCell(36).getCellType() == CellType.NUMERIC
														? Long.toString((long) Row.getCell(36).getNumericCellValue())
														: Row.getCell(36).getStringCellValue());
												puesto = puestosJPA.findByPuesto(Row.getCell(32).getStringCellValue());
												emp.setPuestosEntity(puesto);
												servi = serviciosJPA
														.findByServicio(Row.getCell(33).getStringCellValue());
												emp.setServicioEntity(servi);
												this.empleadosJPA.save(emp);
//												turno = this.trunosJPA
//														.findByTurno(Row.getCell(34).getStringCellValue());
//												if (turno == null) {
//													turno = TurnosEntity.builder()
//															.turno(Row.getCell(34).getStringCellValue())
//															.horario(Row.getCell(35).getStringCellValue()).empleado(emp)
//															.build();
//													this.trunosJPA.save(turno);
//												}
												banco = this.bancosJPA
														.findByBanco(Row.getCell(30).getStringCellValue());
												if (banco == null) {
													banco = BancosEntity.builder()
															.banco(Row.getCell(30).getStringCellValue())
															.nombre(Row.getCell(30).getStringCellValue()).build();
													this.bancosJPA.save(banco);
												}
												cuenta = this.cuentasJPA
														.findByCuenta(Row.getCell(31).getStringCellValue());
												if (cuenta == null) {
													cuenta = CuentasEntity.builder().bancoE(banco).empleadoC(emp)
															.cuenta(Row.getCell(31).getStringCellValue())
															.estatus("ALTA")
															.alta(Row.getCell(29).getCellType() == CellType.NUMERIC
																	? String.valueOf(
																			(int) Row.getCell(29).getNumericCellValue())
																	: Row.getCell(29).getStringCellValue())
															.build();
													this.cuentasJPA.save(cuenta);
												}
												if (!Row.getCell(23).getStringCellValue().equals("No Encontrado")) {
													domi = DomiciliosEntity.builder()
															.calle(Row.getCell(23).getStringCellValue())
															.numExt(Row.getCell(24).getCellType() == CellType.NUMERIC
																	? String.valueOf(
																			(int) Row.getCell(24).getNumericCellValue())
																	: Row.getCell(24).getStringCellValue())
															.numInt(Row.getCell(25) != null
																	? Row.getCell(25).getCellType() == CellType.NUMERIC
																			? String.valueOf((int) Row.getCell(25)
																					.getNumericCellValue())
																			: Row.getCell(25).getStringCellValue()
																	: "")
															.colonia(Row.getCell(26) != null
																	? Row.getCell(26).getStringCellValue()
																	: "")
															.cp(Row.getCell(27).getCellType() == CellType.NUMERIC
																	? String.valueOf(
																			(int) Row.getCell(27).getNumericCellValue())
																	: Row.getCell(27).getStringCellValue())
															.build();
													domi.setDomiEm(emp);
													this.domiJPA.save(domi);
												}
												if (Row.getCell(20).getCellType() == CellType.NUMERIC) {
													sinavid = this.sinavidJPA.findByNumISSSTE(Row.getCell(38) != null
															? Row.getCell(38).getCellType() == CellType.NUMERIC
																	? String.valueOf((long) Row.getCell(38)
																			.getNumericCellValue())
																	: Row.getCell(38).getStringCellValue()
															: "");
													if (sinavid == null) {
														sinavid = SINAVIDEntity.builder()
																.pagaduria(String.valueOf(
																		(int) Row.getCell(20).getNumericCellValue()))
																.estatus(Row.getCell(19).getStringCellValue())
																.alta(Row.getCell(17).getStringCellValue())
																.fechaRegistro(new Date())
																.nss(Row.getCell(39) != null ? Row.getCell(39)
																		.getCellType() == CellType.NUMERIC
																				? String.valueOf((int) Row.getCell(39)
																						.getNumericCellValue())
																				: Row.getCell(39).getStringCellValue()
																		: "")
																.numISSSTE(Row.getCell(38) != null ? Row.getCell(38)
																		.getCellType() == CellType.NUMERIC
																				? String.valueOf((long) Row.getCell(38)
																						.getNumericCellValue())
																				: Row.getCell(38).getStringCellValue()
																		: "")
																.sueldoSINAVID(BigDecimal
																		.valueOf(Row.getCell(40).getNumericCellValue())
																		.setScale(2, RoundingMode.HALF_UP))
																.sueldoSAR(BigDecimal
																		.valueOf(Row.getCell(41).getNumericCellValue())
																		.setScale(2, RoundingMode.HALF_UP))
																.remTotal(BigDecimal
																		.valueOf(Row.getCell(42).getNumericCellValue())
																		.setScale(2, RoundingMode.HALF_UP))
																.build();
													}
													if (Row.getCell(43) != null
															&& Row.getCell(43).getCellType() == CellType.NUMERIC) {
														Date fechaa = DateUtil
																.getJavaDate(Row.getCell(43).getNumericCellValue());
														sinavid.setFechaAlta(fechaa);
													}
													if (Row.getCell(44) != null
															&& Row.getCell(44).getCellType() == CellType.NUMERIC) {
														Date fechas = DateUtil
																.getJavaDate(Row.getCell(44).getNumericCellValue());
														sinavid.setFechaModSueldo(fechas);
													}
													sinavid.setEmpleado(emp);
													this.sinavidJPA.save(sinavid);
												}
											} catch (Exception err) {
												err.printStackTrace();
											}
										}
									}
								}
							}
//					if (Sheet.getSheetName().equals("Empleados")) {
//						List<ReglasDiasEntity> LReglasDias = reglasDiasRJPA.findAll();
//						ArrayList<TurnosEntity> ALTurnos = new ArrayList<>();
//						for (int r = 1; r <= rows; r++) {
//							Row = Sheet.getRow(r);
//							if (Row == null) {
//								break;
//							} else {
//								TurnosEntity turno = null;
//								turno = trunosRJPA.findByTurno(Row.getCell(9).getStringCellValue().trim());
//								if (turno == null) {
//									turno = TurnosEntity.builder().turno(Row.getCell(9).getStringCellValue().trim())
//											.build();
//									trunosRJPA.save(turno);
//									ALTurnos.add(turno);
//								}
//								String fechaIngreso;
//								Date fechaIngresoD = null;
//								WorkDates workD = new WorkDates();
//								LocalDate localDate = null;
//								try {
//									fechaIngreso = Row.getCell(7).getStringCellValue();
//									String[] splitfechas = fechaIngreso.split("DE");
//									DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
//									localDate = LocalDate.parse(splitfechas[0].trim() + "/"
//											+ workD.getMM(splitfechas[1].trim()) + "/" + splitfechas[2].trim(),
//											formatter);
//									Instant instant = localDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
//									fechaIngresoD = Date.from(instant);
//								} catch (Exception err) {
//									fechaIngresoD = Row.getCell(7).getDateCellValue();
//								}
//								Empleados empleado = Empleados.builder()
//										.id((long) Row.getCell(2).getNumericCellValue())
//										.nombre(Row.getCell(4).getStringCellValue())
//										.apellidop(Row.getCell(5).getStringCellValue())
//										.apellidom(Row.getCell(6).getStringCellValue()).fechaIngreso(fechaIngresoD)
//										.fechaNacimiento(Row.getCell(11).getDateCellValue())
//										.sexo(Row.getCell(12).getStringCellValue())
//										.correo(Row.getCell(13).getStringCellValue())
//										.telefono(Long.toString((long) Row.getCell(14).getNumericCellValue()))
////									.sueldoNeto(BigDecimal.valueOf(Row.getCell(15).getNumericCellValue()))
//										.turnosEm(ALTurnos)
////										.edad((int) Row.getCell(10).getNumericCellValue())
//										.build();
//								this.empleadosJPA.save(empleado);
//								Period periodo = Period.between(localDate, hoy);
//								if (periodo.getMonths() < 6) {
//									VacacionesEntity vacaciones = VacacionesEntity.builder().diasDisfrutados(0)
//											.diasVacaciones(0).diasRestantes(0).empleadoV(empleado).build();
//									this.vacacionesRJPA.save(vacaciones);
//								} else if (periodo.getMonths() >= 6 && periodo.getMonths() < 12) {
//									VacacionesEntity vacaciones = VacacionesEntity.builder().diasDisfrutados(0)
//											.diasVacaciones(10).diasRestantes(10).empleadoV(empleado).build();
//									this.vacacionesRJPA.save(vacaciones);
//								} else {
//									for (ReglasDiasEntity RD : LReglasDias) {
//										if (periodo.getYears() >= RD.getDesde()
//												&& periodo.getYears() <= RD.getAsta()) {
//											VacacionesEntity vacaciones = VacacionesEntity.builder()
//													.diasDisfrutados(0).diasVacaciones(RD.getDias())
//													.diasRestantes(RD.getDias()).empleadoV(empleado).build();
//											this.vacacionesRJPA.save(vacaciones);
//										}
//									}
//								}
//							}
//						}
//					}
							System.gc();
						}

						if (tipoCarga.equals("CCP")) {
							if (Sheet.getSheetName().equals("CPJAL")) {
								for (int r = 0; r <= rows; r++) {
									Row = Sheet.getRow(r);
									if (Row == null) {
										break;
									} else {
										CatCPJALEntity cpj = null;
										cpj = this.catCPJALRepositoryJPA.findByCpAndColonia(
												Row.getCell(1).getStringCellValue().trim(),
												Row.getCell(0).getStringCellValue().trim());
										if (cpj == null) {
											cpj = CatCPJALEntity.builder()
													.colonia(Row.getCell(0).getStringCellValue().trim())
													.cp(Row.getCell(1).getStringCellValue().trim()).build();
											this.catCPJALRepositoryJPA.save(cpj);
										}
									}
								}
							}
						}
						if (tipoCarga.equals("CEMTEL")) {
							for (int r = 1; r <= rows; r++) {
								Row = Sheet.getRow(r);
								if (Row == null) {
									break;
								} else {
									System.out.println(Row.getCell(0).getCellType() == CellType.NUMERIC
											? (long) Row.getCell(0).getNumericCellValue()
											: Long.valueOf(Row.getCell(0).getStringCellValue()));
									Empleados emp = this.empleadosJPA
											.findById(Row.getCell(0).getCellType() == CellType.NUMERIC
													? (long) Row.getCell(0).getNumericCellValue()
													: Long.valueOf(Row.getCell(0).getStringCellValue()));
									if (emp != null) {
										if (emp.getTelefono() == null && emp.getTelefono().isEmpty()) {
											emp.setTelefono(Row.getCell(1).getCellType() == CellType.NUMERIC
													? Long.toString((long) Row.getCell(1).getNumericCellValue())
													: Row.getCell(1).getStringCellValue());
										}
										if (Row.getCell(2).getCellType() != null) {
											emp.setTelefonoEmer(Row.getCell(2).getCellType() == CellType.NUMERIC
													? Long.toString((long) Row.getCell(2).getNumericCellValue())
													: Row.getCell(2).getStringCellValue());
										}
										if (emp.getTelefono().length() > 10)
											emp.setTelefono(emp.getTelefono().substring(0, 10));
										if (emp.getTelefonoEmer().length() > 10)
											emp.setTelefonoEmer(emp.getTelefonoEmer().substring(0, 10));
										this.empleadosJPA.save(emp);
									}
								}
							}
						}
						if (tipoCarga.equals("CEMCURP")) {
							for (int r = 1; r <= rows; r++) {
								Row = Sheet.getRow(r);
								if (Row == null) {
									break;
								} else {
									Empleados emp = this.empleadosJPA
											.findById(Row.getCell(0).getCellType() == CellType.NUMERIC
													? (long) Row.getCell(0).getNumericCellValue()
													: Long.valueOf(Row.getCell(0).getStringCellValue()));
									if (emp != null) {
										emp.setCurp(Row.getCell(1).getStringCellValue());
										emp.setRfc(Row.getCell(2).getStringCellValue());
										this.empleadosJPA.save(emp);
										DomiciliosEntity dom = this.domiJPA.findByDomiEm_Id(emp.getId());
										if (dom == null) {
											if (Row.getCell(3) != null) {
												dom = DomiciliosEntity.builder()
														.calle(Row.getCell(3).getStringCellValue())
														.numExt(Row.getCell(4).getCellType() == CellType.NUMERIC
																? String.valueOf(
																		(int) Row.getCell(4).getNumericCellValue())
																: Row.getCell(4).getStringCellValue())
														.numInt(Row.getCell(5) != null
																? Row.getCell(5).getCellType() == CellType.NUMERIC
																		? String.valueOf((int) Row.getCell(5)
																				.getNumericCellValue())
																		: Row.getCell(5).getStringCellValue()
																: "")
														.colonia(Row.getCell(6) != null
																? Row.getCell(6).getStringCellValue()
																: "")
														.cp(Row.getCell(7).getCellType() == CellType.NUMERIC
																? String.valueOf(
																		(int) Row.getCell(7).getNumericCellValue())
																: Row.getCell(7).getStringCellValue())
														.domiEm(emp).build();
												this.domiJPA.save(dom);
											}
										}
										if (Row.getCell(8) != null) {
											SINAVIDEntity sinavid = this.sinavidJPA.findByEmpleado_Id(emp.getId());
											if (sinavid == null) {
												sinavid = SINAVIDEntity.builder().empleado(emp)
														.pagaduria(String
																.valueOf((int) Row.getCell(8).getNumericCellValue()))
														.build();
												this.sinavidJPA.save(sinavid);
											}
										}
									}
								}
							}
						}
						if (tipoCarga.equals("CEXTSINAVID")) {
							for (int r = 1; r <= rows; r++) {
								Row = Sheet.getRow(r);
								if (Row == null) {
									break;
								} else {
									System.out.println(Row.getCell(3).getStringCellValue());
									Empleados emp = this.empleadosJPA.findByCurp(Row.getCell(3).getStringCellValue());
									if (emp != null) {
										HistoricoExtSINAVIDEntity hisExt = this.historicoExtJPA
												.findByEmpleado_IdAndFileName(emp.getId(), fileProces.getName());
										if (hisExt == null) {
											Date fechaA = DateUtil.getJavaDate(Row.getCell(12).getNumericCellValue());
											Date fechaM = null;
											if (Row.getCell(13) != null) {
												fechaM = DateUtil.getJavaDate(Row.getCell(13).getNumericCellValue());
											}
											hisExt = HistoricoExtSINAVIDEntity.builder()
													.disCve((int) Row.getCell(0).getNumericCellValue())
													.numRamo((int) Row.getCell(1).getNumericCellValue())
													.pagaduria(Row.getCell(2).getCellType() == CellType.NUMERIC
															? String.valueOf((int) Row.getCell(2).getNumericCellValue())
															: Row.getCell(2).getStringCellValue())
													.fechaAlta(fechaA).fechaModSueldo(fechaM).fechaGen(fechaCarga)
													.fileName(fileProces.getName())
													.tipoNombramiento((int) Row.getCell(11).getNumericCellValue())
													.sueldoISSSTE(
															BigDecimal.valueOf(Row.getCell(14).getNumericCellValue())
																	.setScale(2, RoundingMode.HALF_UP))
													.sueldoSAR(BigDecimal.valueOf(Row.getCell(17).getNumericCellValue())
															.setScale(2, RoundingMode.HALF_UP))
													.remTotal(BigDecimal.valueOf(Row.getCell(18).getNumericCellValue())
															.setScale(2, RoundingMode.HALF_UP))
													.claveCobro(Row.getCell(15).getCellType() == CellType.NUMERIC
															? String.valueOf(
																	(long) Row.getCell(15).getNumericCellValue())
															: Row.getCell(15).getStringCellValue())
													.nss(Row.getCell(6) != null
															? Row.getCell(6).getCellType() == CellType.NUMERIC
																	? String.valueOf(
																			(long) Row.getCell(6).getNumericCellValue())
																	: Row.getCell(6).getStringCellValue()
															: "")
													.numISSSTE(
															Row.getCell(5) != null
																	? Row.getCell(5).getCellType() == CellType.NUMERIC
																			? String.valueOf((long) Row.getCell(5)
																					.getNumericCellValue())
																			: Row.getCell(5).getStringCellValue()
																	: "")
													.empleado(emp).build();
										}
										hisExt.setNss(Row.getCell(6) != null
												? Row.getCell(6).getCellType() == CellType.NUMERIC
														? String.valueOf((long) Row.getCell(6).getNumericCellValue())
														: Row.getCell(6).getStringCellValue()
												: "");
										hisExt.setNumISSSTE(Row.getCell(5) != null
												? Row.getCell(5).getCellType() == CellType.NUMERIC
														? String.valueOf((long) Row.getCell(5).getNumericCellValue())
														: Row.getCell(5).getStringCellValue()
												: "");
										hisExt.setClaveCobro(Row.getCell(15).getCellType() == CellType.NUMERIC
												? String.valueOf((long) Row.getCell(15).getNumericCellValue())
												: Row.getCell(15).getStringCellValue());
										this.historicoExtJPA.save(hisExt);
										SINAVIDEntity sinavid = this.sinavidJPA.findByEmpleado_Id(emp.getId());
										if (sinavid == null) {
											sinavid = new SINAVIDEntity();
										}
										sinavid.setPagaduria(
												String.valueOf((int) Row.getCell(2).getNumericCellValue()));
										sinavid.setEstatus(
												sinavid.getEstatus() == null ? "YA ALTA" : sinavid.getEstatus());
										sinavid.setAlta(sinavid.getAlta() == null ? "YA ALTA" : sinavid.getAlta());
										sinavid.setFechaRegistro(sinavid.getFechaRegistro() == null ? new Date()
												: sinavid.getFechaRegistro());
										sinavid.setNss(Row.getCell(6) != null
												? Row.getCell(6).getCellType() == CellType.NUMERIC
														? String.valueOf((long) Row.getCell(6).getNumericCellValue())
														: Row.getCell(6).getStringCellValue()
												: "");
										sinavid.setNumISSSTE(Row.getCell(5) != null
												? Row.getCell(5).getCellType() == CellType.NUMERIC
														? String.valueOf((long) Row.getCell(5).getNumericCellValue())
														: Row.getCell(5).getStringCellValue()
												: "");
										sinavid.setSueldoSINAVID(
												BigDecimal.valueOf(Row.getCell(14).getNumericCellValue()).setScale(2,
														RoundingMode.HALF_UP));
										sinavid.setSueldoSAR(BigDecimal.valueOf(Row.getCell(17).getNumericCellValue())
												.setScale(2, RoundingMode.HALF_UP));
										sinavid.setRemTotal(BigDecimal.valueOf(Row.getCell(18).getNumericCellValue())
												.setScale(2, RoundingMode.HALF_UP));
										sinavid.setEmpleado(emp);
										if (emp.getSinavid() != null) {
											sinavid.setFechaAlta(emp.getSinavid().getFechaAlta() != null
													? emp.getSinavid().getFechaAlta()
													: DateUtil.getJavaDate(Row.getCell(12).getNumericCellValue()));
										} else {
											sinavid.setFechaAlta(
													DateUtil.getJavaDate(Row.getCell(12).getNumericCellValue()));
										}
										this.sinavidJPA.save(sinavid);
									}
								}
							}
						}
						if (tipoCarga.equals("CNOMMT4")) {
							for (int r = 1; r <= rows; r++) {
								Row = Sheet.getRow(r);
								if (Row == null) {
									break;
								} else {
									Empleados emp = this.empleadosJPA
											.findById(Row.getCell(5).getCellType() == CellType.NUMERIC
													? (long) Row.getCell(5).getNumericCellValue()
													: Long.valueOf(Row.getCell(5).getStringCellValue()));
									if (emp != null) {
										DateFormat df = new SimpleDateFormat("dd/MM/yyyy");
										if (emp.getCurp() == null)
											emp.setCurp(Row.getCell(10).getStringCellValue());
										if (emp.getRfc() == null)
											emp.setRfc(Row.getCell(9).getStringCellValue());
										if (emp.getFechaIngreso() == null) {
											Date fecha = DateUtil.getJavaDate(Row.getCell(11).getNumericCellValue());
											emp.setFechaIngreso(fecha);
										}
										if (emp.getFechaIngresoH() == null) {
											Date fecha = DateUtil.getJavaDate(Row.getCell(12).getNumericCellValue());
											emp.setFechaIngresoH(fecha);
										}
										if (emp.getServicioEntity() == null) {
											ServiciosEntity servicio = this.serviciosJPA
													.findByServicio(Row.getCell(45).getStringCellValue());
											if (servicio != null)
												emp.setServicioEntity(servicio);
										}
										if (emp.getPuestosEntity() == null) {
											PuestosEntity puesto = this.puestosJPA
													.findByPuesto(Row.getCell(42).getStringCellValue());
											emp.setPuestosEntity(puesto);
										}
										this.empleadosJPA.save(emp);
										List<AsignacionTurnoEntity> ast = this.asignaTurJPA
												.findByEmpleado_Id(emp.getId());
										if (ast == null || ast.isEmpty()) {
											TurnosEntity turno = this.trunosJPA
													.findByCodigo(Row.getCell(23).getCellType() == CellType.NUMERIC
															? Long.toString(
																	(long) Row.getCell(23).getNumericCellValue())
															: Row.getCell(23).getStringCellValue());
											HorariosEntity horario = this.horariosJPA
													.findByCodigo(Row.getCell(25).getCellType() == CellType.NUMERIC
															? Long.toString(
																	(long) Row.getCell(25).getNumericCellValue())
															: Row.getCell(25).getStringCellValue());
											AsignacionTurnoEntity asigna = AsignacionTurnoEntity.builder().empleado(emp)
													.turno(turno).horario(horario).build();
											this.asignaTurJPA.save(asigna);
										}
									}
								}
							}
						}
						if (tipoCarga.equals("CTUR")) {
							for (int r = 1; r <= rows; r++) {
								Row = Sheet.getRow(r);
								if (Row == null) {
									break;
								} else {
									TurnosEntity tur = TurnosEntity.builder()
											.codigo(Row.getCell(0).getCellType() == CellType.NUMERIC
													? Integer.toString((int) Row.getCell(0).getNumericCellValue())
													: (Row.getCell(0).getStringCellValue()))
											.turno(Row.getCell(1).getStringCellValue()).build();
									this.trunosJPA.save(tur);
								}
							}
						}
						if (tipoCarga.equals("CHOR")) {
							for (int r = 1; r <= rows; r++) {
								Row = Sheet.getRow(r);
								if (Row == null) {
									break;
								} else {
									HorariosEntity hor = HorariosEntity.builder()
											.codigo(Row.getCell(0).getCellType() == CellType.NUMERIC
													? Integer.toString((int) Row.getCell(0).getNumericCellValue())
													: (Row.getCell(0).getStringCellValue()))
											.horario(Row.getCell(1).getStringCellValue()).build();
									this.horariosJPA.save(hor);
								}
							}
						}
						if (tipoCarga.equals("CMTESON")) {
							for (int r = 1; r <= rows; r++) {
								Row = Sheet.getRow(r);
								if (Row == null) {
									break;
								} else {
									MotivoTESONEntity mot = MotivoTESONEntity.builder()
											.codigo(Row.getCell(0).getCellType() == CellType.NUMERIC
													? Integer.toString((int) Row.getCell(0).getNumericCellValue())
													: (Row.getCell(0).getStringCellValue()))
											.motivo(Row.getCell(1).getStringCellValue()).build();
									this.motivoTesonJPA.save(mot);
								}
							}
						}
						System.gc();
					}
					if (tipoCarga.equals("CEXTSINAVID")) {
						ExtractoSINAVIDFilesEntity exfile = ExtractoSINAVIDFilesEntity.builder()
								.fileName(fileProces.getName()).fechaGen(fechaCarga)
								.fileAlta(Files.readAllBytes(fileProces.toPath())).build();
						this.extraSINAVIDJPA.save(exfile);
					}
				}
			} catch (Exception err) {
				err.printStackTrace();
				throw new Exception(err);
			} finally {
				try {
					if (Workbook != null)
						Workbook.close();
					fileProces.delete();
				} catch (Exception ex) {
					ex.printStackTrace();
					throw new Exception(ex);
				}
			}
		} catch (Exception err) {
			err.printStackTrace();
		}
		System.gc();
	}
//	private boolean isRowEmpty(XSSFRow row) {
//		if (row == null) {
//			return true; // Considera null como fila vacía
//		}
//		for (int i = row.getFirstCellNum(); i < row.getLastCellNum(); i++) {
//			XSSFCell cell = row.getCell(i);
//			if (cell != null && cell.getCellType() != CellType.BLANK) {
//				// Si encuentra una celda que no es nula y no está en blanco, la fila no está
//				// vacía
//				return false;
//			}
//		}
//		// Si todas las celdas son nulas o están en blanco, la fila está vacía
//		return true;
//	}

	private String agregaCeros(int cuantos, int leng, String valor) {
		int faltan = cuantos - leng;
		for (int c = 0; c <= faltan; c++) {
			valor = "0" + valor;
		}
		return valor;
	}
}