package com.gestion.empleados.repository;

import java.io.Serializable;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gestion.empleados.entity.QuincenaCatEntity;
import com.gestion.empleados.entity.ValesDespensaEntity;


public interface ValesDespensaRepositoryJPA extends JpaRepository<ValesDespensaEntity, Serializable>{
	public ValesDespensaEntity findByFolio(String folio);
	public Long countByEntregadoIsTrue();
	public Long countByEntregadoIsFalse();
	public Page<ValesDespensaEntity> findByQuinCat(QuincenaCatEntity quinCat, Pageable pageable);
	public List<ValesDespensaEntity> findByEntregadoIsFalseAndQuinCat_idQNA(String idQNA);
	public List<ValesDespensaEntity> findByQuinCat_idQNA(String idQNA);
	public List<ValesDespensaEntity> findBynLoteAndQuinCat_idQNA(int lote,String idQNA);
	@Query("SELECT DISTINCT q.nLote FROM ValesDespensaEntity q  "+
			"WHERE  q.quinCat.idQNA = :idQNA")
	public List<Integer> findByFolios(@Param("idQNA") String idQNA);
	public List<ValesDespensaEntity> findByBloqueoIsTrueAndQuinCat_idQNA(String idQNA);
}
