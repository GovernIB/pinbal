/**
 * 
 */
package es.caib.pinbal.logic.helper;

import es.caib.pinbal.logic.intf.dto.*;
import es.caib.pinbal.logic.intf.dto.regles.ServeiReglaDto;
import es.caib.pinbal.persist.entity.*;
import es.caib.pinbal.persist.entity.llistat.LlistatConsulta;
import es.caib.pinbal.persist.entity.llistat.LlistatHistoricConsulta;
import ma.glasnost.orika.*;
import ma.glasnost.orika.impl.DefaultMapperFactory;
import ma.glasnost.orika.metadata.ClassMapBuilder;
import ma.glasnost.orika.metadata.Type;
import org.joda.time.DateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Helper per al mapeig de classes del model a DTOs.
 * 
 * @author Limit Tecnologies <limit@limit.es>
 */
@Component
public class DtoMappingHelper {

	private MapperFactory mapperFactory;

	@SuppressWarnings("deprecation")
	public DtoMappingHelper() {
		mapperFactory = new DefaultMapperFactory.Builder().build();
		// Mapeig d'entitats
		mapperFactory.registerClassMap(ClassMapBuilder.map(Servei.class, ServeiDto.class).byDefault().toClassMap());
		mapperFactory.registerClassMap(ClassMapBuilder.map(Entitat.class, EntitatDto.class).byDefault().toClassMap());
		mapperFactory.getConverterFactory().registerConverter(new CustomConverter<EntitatUsuari, EntitatUsuariDto>() {
			public EntitatUsuariDto convert(EntitatUsuari source, Type<? extends EntitatUsuariDto> destinationClass, MappingContext mappingContext) {
                UsuariDto usuariDto = new UsuariDto(
                        source.getUsuari().getCodi(),
                        source.getUsuari().getNif(),
                        source.getUsuari().getNom(),
                        source.getUsuari().isInicialitzat(),
                        source.getUsuari().isNoInicialitzatNif(),
                        source.getUsuari().isNoInicialitzatCodi());
                usuariDto.setJustificantGestionatPerAplicacio(source.getUsuari().isJustificantGestionatPerAplicacio());
                return new EntitatUsuariDto(
                        usuariDto,
                        source.getDepartament(),
                        source.isPrincipal(),
                        source.isRepresentant(),
                        source.isDelegat(),
                        source.isAuditor(),
                        source.isAplicacio(),
                        source.isActiu());
			}
		});
		// Mapeig de procediments
		mapperFactory.registerClassMap(
				ClassMapBuilder.map(Procediment.class, ProcedimentDto.class).field("entitat.id", "entitatId").field(
						"entitat.nom",
						"entitatNom").byDefault().toClassMap());
		// Mapeig de consultes
		mapperFactory.registerClassMap(
				ClassMapBuilder.map(Consulta.class, ConsultaDto.class).
						field("createdDate", "creacioData").
						field("funcionariDocumentNum", "funcionariNif").
						field("pare.id", "pareId").
						field("procediment.codi", "procedimentCodi").
						field("serveiScsp.descripcio", "serveiDescripcio").
						exclude("dadesEspecifiques").
						exclude("createdBy").
						exclude("createdByCodi").
						customize(new CustomMapper<Consulta, ConsultaDto>() {
							@Override
							public void mapAtoB(Consulta consulta, ConsultaDto consultaDto, MappingContext context) {
								super.mapAtoB(consulta, consultaDto, context);
								consultaDto.setCreacioUsuari(creacioUsuari(consulta, mapperFacade));
							}
						}).
						byDefault().toClassMap());
		// Mapeig de llistat de consultes
		mapperFactory.registerClassMap(
				ClassMapBuilder.map(LlistatConsulta.class, ConsultaDto.class).
						field("peticioId", "scspPeticionId").
						field("solicitudId", "scspSolicitudId").
						field("serveiNom", "serveiDescripcio").
						field("data", "creacioData").
						field("usuariCodi", "creacioUsuari.codi").
						field("usuariNom", "creacioUsuari.nom").
						customize(new CustomMapper<LlistatConsulta, ConsultaDto>() {
							@Override
							public void mapAtoB(LlistatConsulta llistatConsulta, ConsultaDto consultaDto, MappingContext context) {
								super.mapAtoB(llistatConsulta, consultaDto, context);
								consultaDto.setEstat(llistatConsulta.getEstat().name());
							}
						}).
						byDefault().toClassMap());
		// Mapeig de historic de consultes
		mapperFactory.registerClassMap(
				ClassMapBuilder.map(HistoricConsulta.class, ConsultaDto.class).
						field("createdDate", "creacioData").
						field("funcionariDocumentNum", "funcionariNif").
						field("pare.id", "pareId").
						field("procediment.codi", "procedimentCodi").
						field("serveiScsp.descripcio", "serveiDescripcio").
						exclude("dadesEspecifiques").
						exclude("createdBy").
						exclude("createdByCodi").
						customize(new CustomMapper<HistoricConsulta, ConsultaDto>() {
							@Override
							public void mapAtoB(HistoricConsulta consulta, ConsultaDto consultaDto, MappingContext context) {
								super.mapAtoB(consulta, consultaDto, context);
								consultaDto.setCreacioUsuari(creacioUsuari(consulta, mapperFacade));
							}
						}).
						byDefault().toClassMap());
		// Mapeig de historic de llistat de consultes
		mapperFactory.registerClassMap(
				ClassMapBuilder.map(LlistatHistoricConsulta.class, ConsultaDto.class).
						field("peticioId", "scspPeticionId").
						field("solicitudId", "scspSolicitudId").
						field("serveiNom", "serveiDescripcio").
						field("data", "creacioData").
						field("usuariCodi", "creacioUsuari.codi").
						field("usuariNom", "creacioUsuari.nom").
						customize(new CustomMapper<LlistatHistoricConsulta, ConsultaDto>() {
							@Override
							public void mapAtoB(LlistatHistoricConsulta llistatConsulta, ConsultaDto consultaDto, MappingContext context) {
								super.mapAtoB(llistatConsulta, consultaDto, context);
								consultaDto.setEstat(llistatConsulta.getEstat().name());
							}
						}).
						byDefault().toClassMap());
		// Mapeig d'informes d'usuaris
		mapperFactory.registerClassMap(
				ClassMapBuilder.map(EntitatUsuari.class, InformeUsuariDto.class).
						field("usuari.codi", "codi").
						field("usuari.nif", "nif").
						field("usuari.nom", "nom").
						field("departament", "departament").
						field("entitat", "entitat").byDefault().toClassMap());
		mapperFactory.registerClassMap(
				ClassMapBuilder.map(Usuari.class, UsuariDto.class)
						.customize(new CustomMapper<Usuari, UsuariDto>() {
							@Override
							public void mapAtoB(Usuari usuari, UsuariDto usuariDto, MappingContext context) {
								super.mapAtoB(usuari, usuariDto, context);
								usuariDto.setNumElementsPagina(NumElementsPaginaEnum.fromElements(usuari.getNumElementsPagina()));
							}
						})
						.exclude("numElementsPagina")
						.byDefault().toClassMap());
		mapperFactory.getConverterFactory().registerConverter(new CustomConverter<DateTime, Date>() {
			public Date convert(DateTime source, Type<? extends Date> destinationClass, MappingContext mappingContext) {
				return source.toDate();
			}
		});
		// Mapeig de camps de serveis
		mapperFactory.registerClassMap(
				ClassMapBuilder.map(ServeiCamp.class, ServeiCampDto.class).byDefault().toClassMap());
		// Mapeig de camps de organismes cessionaris
		mapperFactory.registerClassMap(
				ClassMapBuilder.map(ClauPrivada.class, ClauPrivadaDto.class).
						field("organisme.id", "organismeId").
						field("organisme.nom", "organismeNom").
						field("organisme.cif", "organismeCif").
						byDefault().toClassMap());
		mapperFactory.registerClassMap(
				ClassMapBuilder.map(ConfigGroup.class, ConfigGroupDto.class).byDefault().toClassMap());
		mapperFactory.registerClassMap(
				ClassMapBuilder.map(Config.class, ConfigDto.class)
						.field("type.code", "typeCode")
						.customize(new CustomMapper<Config, ConfigDto>() {
							@Override
							public void mapAtoB(Config config, ConfigDto configDto, MappingContext context) {
								super.mapAtoB(config, configDto, context);
								configDto.setValidValues(config.getType().getValidValues());
							}
						})
						.byDefault().toClassMap());
		mapperFactory.registerClassMap(
				ClassMapBuilder.map(OrganGestor.class, OrganGestorDto.class).
						field("pare.codi", "pareCodi").
						field("pare.nom", "pareNom").
						field("entitat.nom", "entitatNom").
						byDefault().toClassMap());
		mapperFactory.registerClassMap(
				ClassMapBuilder.map(IntegracioAccioEntity.class, IntegracioAccioDto.class).						
						byDefault().toClassMap());
		mapperFactory.registerClassMap(
				ClassMapBuilder.map(IntegracioAccioParamEntity.class, IntegracioAccioParamDto.class).						
						byDefault().toClassMap());
		mapperFactory.registerClassMap(
				ClassMapBuilder.map(ServeiCampGrup.class, ServeiCampGrupDto.class).
						field("pare.id", "pareId").
						byDefault().toClassMap());
		mapperFactory.registerClassMap(
				ClassMapBuilder.map(ServeiRegla.class, ServeiReglaDto.class).
						customize(new CustomMapper<ServeiRegla, ServeiReglaDto>() {
							@Override
							public void mapAtoB(ServeiRegla serveiRegla, ServeiReglaDto serveiReglaDto, MappingContext context) {
								serveiReglaDto.setId(serveiRegla.getId());
								serveiReglaDto.setNom(serveiRegla.getNom());
								serveiReglaDto.setServeiId(serveiRegla.getServei().getId());
								serveiReglaDto.setModificat(serveiRegla.getModificat());
								serveiReglaDto.setModificatValor(serveiRegla.getModificatValor() != null ? new LinkedHashSet<String>(serveiRegla.getModificatValor()) : new LinkedHashSet<String>());
								serveiReglaDto.setAfectatValor(serveiRegla.getAfectatValor() != null ? new LinkedHashSet<String>(serveiRegla.getAfectatValor()) : new LinkedHashSet<String>());
								serveiReglaDto.setAccio(serveiRegla.getAccio());
								serveiReglaDto.setOrdre(serveiRegla.getOrdre());
							}
						}).
//						byDefault().
						toClassMap());
		mapperFactory.build();
	}

	public MapperFacade getMapperFacade() {
		return mapperFactory.getMapperFacade();
	}

	public <T> T convertir(Object source, Class<T> targetType) {
		if (source == null)
			return null;
		return getMapperFacade().map(source, targetType);
	}

	public <T> List<T> convertirList(List<?> items, Class<T> targetType) {
		if (items == null)
			return null;
		return getMapperFacade().mapAsList(items, targetType);
	}

	public <T> Set<T> convertirSet(Set<?> items, Class<T> targetType) {
		if (items == null)
			return null;
		return getMapperFacade().mapAsSet(items, targetType);
	}

	public <S, D> Page<D> pageEntities2pageDto(Page<S> pageEntities, Class<D> destinationClass, Pageable pageable) {
		return new PageImpl<D>(
				this.getMapperFacade().mapAsList(pageEntities.getContent(), destinationClass),
				pageable != null ? pageable : Pageable.unpaged(),
				pageEntities.getTotalElements());
	}


	/**
	 * Obté l'usuari de creació d'una consulta. createdBy és un Optional i Orika no el
	 * desembolica, per això es mapeja explícitament. Si l'usuari ja no existeix (l'històric no
	 * té clau forana cap a l'usuari), es retorna un usuari només amb el codi desat a la
	 * consulta, perquè els llistats i el detall el puguin mostrar.
	 */
	private static UsuariDto creacioUsuari(SuperConsulta consulta, MapperFacade mapperFacade) {
		if (consulta.getCreatedBy().isPresent()) {
			return mapperFacade.map(consulta.getCreatedBy().get(), UsuariDto.class);
		}
		String codi = consulta.getCreatedByCodi();
		if (codi == null) {
			return null;
		}
		UsuariDto usuari = new UsuariDto();
		usuari.setCodi(codi);
		usuari.setNom(codi);
		usuari.setNoInicialitzatCodi(true);
		return usuari;
	}

}
