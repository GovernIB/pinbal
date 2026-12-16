<%@ page import="es.caib.pinbal.back.helper.AvisHelper" %>
<%@ page import="es.caib.pinbal.back.helper.UsuariHelper" %>
<%@ page import="es.caib.pinbal.back.helper.RolHelper" %>
<%@ page import="es.caib.pinbal.back.helper.EntitatHelper" %>
<%@ page import="es.caib.pinbal.back.helper.ServeiHelper" %>
<%@ page import="es.caib.pinbal.back.helper.PeticionsMultiplesPendentsHelper" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%@ taglib uri="http://www.opensymphony.com/sitemesh/decorator" prefix="decorator"%>
<%@ taglib tagdir="/WEB-INF/tags/pinbal" prefix="pbl" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags"%>
<%
	pageContext.setAttribute(
			"sessionEntitats",
			EntitatHelper.getEntitats(request));
	pageContext.setAttribute(
			"sessionEntitatActualIndex",
			EntitatHelper.getEntitatActualIndex(request));
	pageContext.setAttribute(
			"isRepresentantEntitatActual",
			EntitatHelper.isRepresentantEntitatActual(request));
	pageContext.setAttribute(
			"isDelegatEntitatActual",
			EntitatHelper.isDelegatEntitatActual(request));
	pageContext.setAttribute(
			"isAuditorEntitatActual",
			EntitatHelper.isAuditorEntitatActual(request));
	pageContext.setAttribute(
			"requestParameterCanviEntitat",
			EntitatHelper.getRequestParameterCanviEntitat());
	if (RolHelper.isRolActualDelegat(request)) {
		es.caib.pinbal.logic.intf.dto.EntitatDto entitat = EntitatHelper.getEntitatActual(request);
		if (entitat != null) {
			pageContext.setAttribute(
					"sessionServeis",
					ServeiHelper.getServeis(request));
		}
	}
	pageContext.setAttribute(
			"dadesUsuariActual",
			UsuariHelper.getDadesUsuariActual(request));
	pageContext.setAttribute(
			"rolActual",
			RolHelper.getRolActual(request));
	pageContext.setAttribute(
			"rolsUsuariActual",
			RolHelper.getRolsUsuariActual(request));
	pageContext.setAttribute(
			"isRolActualAdministrador",
			RolHelper.isRolActualAdministrador(request));
	pageContext.setAttribute(
			"isRolActualRepresentant",
			RolHelper.isRolActualRepresentant(request));
	pageContext.setAttribute(
			"isRolActualDelegat",
			RolHelper.isRolActualDelegat(request));
	pageContext.setAttribute(
			"isRolActualAuditor",
			RolHelper.isRolActualAuditor(request));
	pageContext.setAttribute(
			"isRolActualSuperauditor",
			RolHelper.isRolActualSuperauditor(request));
	pageContext.setAttribute(
			"countConsultesMultiplesPendents",
			PeticionsMultiplesPendentsHelper.countPendents(request));
	pageContext.setAttribute(
			"avisos",
			AvisHelper.getAvisos(request));

%>
<c:set var="hiHaEntitats" value="${fn:length(sessionEntitats) > 0}"/>
<c:set var="hiHaMesEntitats" value="${fn:length(sessionEntitats) > 1}"/>
<c:set var="entitatActual" value="${sessionEntitats[sessionEntitatActualIndex]}"/>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="utf-8">
	<title>Pinbal - <decorator:title default="Benvinguts" /></title>
	<meta name="viewport" content="width=device-width, initial-scale=1.0"/>
	<meta name="description" content=""/>
	<meta name="author" content=""/>
	<script type="text/javascript">const ctxPath = "${pageContext.request.contextPath}"</script>
	<!-- Estils CSS -->
	<link href="<c:url value="/webjars/bootstrap/3.3.6/css/bootstrap.min.css"/>" rel="stylesheet"/>
	<link href="<c:url value="/webjars/font-awesome/5.13.1/css/all.min.css"/>" rel="stylesheet"/>
	<link href="<c:url value="/css/estils.css"/>" rel="stylesheet">
	<link rel="shortcut icon" href="<c:url value="/img/favicon.png"/>" type="image/x-icon" />
	<script src="<c:url value="/webjars/jquery/1.12.4/jquery.min.js"/>"></script>
	<!-- Llibreria per a compatibilitat amb HTML5 -->
	<!--[if lt IE 9]>
		<script src="http://html5shim.googlecode.com/svn/trunk/html5.js"></script>
	<![endif]-->
	<script src="<c:url value="/webjars/bootstrap/3.3.6/js/bootstrap.min.js"/>"></script>
	<script src="<c:url value="/webjars/font-awesome/5.13.1/js/all.min.js"/>"></script>
	<script src="<c:url value="/js/webutil.modal.js"/>"></script>
	<script src="<c:url value="/js/webutil.modalcontent.js"/>"></script>
	<decorator:head />
<style>
body {
	background-image:url(<c:url value="/img/background-pattern.png"/>);
	color:#666666;
	padding-top: 120px;
}
.navbar-app {
	background-color: #ff9523;
}
.datepicker {
	padding-left: 12px;
	padding-right: 12px;
}
.nova-consulta-menu {
	max-height: 400px;
	overflow-y: scroll;
	scrollbar-gutter: stable both-edges;
	white-space: nowrap;
	width: 1000px;
	min-width: 1000px;
	max-width: 1000px;
	left: auto;
	right: 0;
}
/* Responsive: on small screens use available width instead of fixed 1000px */
@media (max-width: 1023px) {
	.nova-consulta-menu {
		width: calc(100vw - 24px);
		min-width: calc(100vw - 24px);
		max-width: calc(100vw - 24px);
	}
}
.nova-consulta-filter { padding: 8px 10px; }
.nova-consulta-filter input { width: 100%; }
.nova-consulta-item > a { display: block; }
.nova-consulta-item.default-service > a { font-weight: bold; background-color: #ffe8b3; }
.nova-consulta-item.default-service > a:hover { background-color: #ffdf99; }
#btNovaConsulta {
	border-top-right-radius: 4px !important;
	border-bottom-right-radius: 4px !important;
}
</style>
</head>
<body>
	<div class="navbar navbar-default navbar-fixed-top navbar-app" role="navigation">
		<div class="container-fluid container-caib">
			<div class="navbar-header">
				<div class="navbar-brand">
					<div id="govern-logo" class="pull-left">
						<img id="govern-img" src="<c:url value="/img/govern-logo.png"/>" height="65" alt="<spring:message code="decorator.govern"/>" />
					</div>
					<div id="app-logo" class="pull-left">
						<img id="app-img" src="<c:url value="/img/logo-pinbal-w.png"/>" height="65" alt="<spring:message code="decorator.pinbal"/>" />
					</div>
				</div>
			</div>
			<div class="navbar-collapse collapse">
				<div class="nav navbar-nav navbar-right">
					<ul class="list-inline pull-right">
						<c:if test="${hiHaEntitats}">
							<li class="dropdown">
								<c:choose>
									<c:when test="${hiHaMesEntitats}">
										<a id="menu_entitat" href="#" class="dropdown-toggle" data-toggle="dropdown">
											<i class="fas fa-university"></i> ${entitatActual.nom}
											<b class="caret caret-white"></b>
										</a>
										<ul class="dropdown-menu">
											<c:forEach var="entitat" items="${sessionEntitats}" varStatus="status">
												<c:if test="${entitat.id != entitatActual.id}">
													<c:url var="urlCanviEntitat" value="/index">
														<c:param name="${requestParameterCanviEntitat}" value="${entitat.id}"/>
													</c:url>
													<li><a href="${urlCanviEntitat}">${entitat.nom}</a></li>
												</c:if>
											</c:forEach>
										</ul>
										<script type="application/javascript">
											$("#menu_entitat").dropdown();
										</script>
									</c:when>
									<c:otherwise><i class="fas fa-university"></i> ${entitatActual.nom}</c:otherwise>
								</c:choose>
							</li>
						</c:if>
						<li class="dropdown">
							<c:choose>
								<c:when test="${fn:length(rolsUsuariActual) > 1}">
									<a id="menu_rol" href="#" data-toggle="dropdown">
										<i class="far fa-id-card"></i>
										<spring:message code="decorator.menu.rol.${rolActual}"/>
										<span class="caret caret-white"></span>
									</a>
									<ul class="dropdown-menu">
										<c:forEach var="rol" items="${rolsUsuariActual}">
											<c:if test="${rol != rolActual}">
												<li>
													<c:url value="/index" var="canviRolUrl">
														<c:param name="canviRol">${rol}</c:param>
													</c:url>
													<a href="${canviRolUrl}"><spring:message code="decorator.menu.rol.${rol}"/></a>
												</li>
											</c:if>
										</c:forEach>
									</ul>
									<script type="application/javascript">
										$("#menu_rol").dropdown();
									</script>
								</c:when>
								<c:otherwise>
									<c:if test="${not empty rolActual}"><span class="far fa-id-card"></span>&nbsp;<spring:message code="decorator.menu.rol.${rolActual}"/></c:if>
								</c:otherwise>
							</c:choose>
						</li>
						<li class="dropdown">
							<a id="menu_user" href="#" data-toggle="dropdown">
								<span class="fa fa-user"></span>
								<c:choose>
									<c:when test="${not empty dadesUsuariActual}">${dadesUsuariActual.nom}</c:when>
									<c:otherwise>${pageContext.request.userPrincipal.name}</c:otherwise>
								</c:choose>
								<span class="caret caret-white"></span>
							</a>
							<ul class="dropdown-menu">
								<li>
									<a id="menu_user_configuracio" href="<c:url value="/usuari/configuracio"/>" data-toggle="modal">
										<span class="fa fa-cog"></span> <spring:message code="decorator.menu.configuracio.user"/>
									</a>
								</li>
								<c:choose>
									<c:when test="${isRolActualAdministrador}">
										<li>
											<a href="https://github.com/GovernIB/pinbal/raw/pinbal-1.4/doc/pdf/01_pinbal_usuari_admin.pdf" target="_blank">
												<span class="fa fa-file"></span> <spring:message code="decorator.menu.manual.admin"/>
											</a>
										</li>
									</c:when>
									<c:when test="${isRolActualRepresentant}">
										<li>
											<a href="https://github.com/GovernIB/pinbal/raw/pinbal-1.4/doc/pdf/02_pinbal_usuari_representant.pdf" target="_blank">
												<span class="fa fa-file"></span> <spring:message code="decorator.menu.manual.representant"/>
											</a>
										</li>
									</c:when>
									<c:when test="${isRolActualDelegat}">
										<li>
											<a href="https://github.com/GovernIB/pinbal/raw/pinbal-1.4/doc/pdf/03_pinbal_usuari_delegat.pdf" target="_blank">
												<span class="fa fa-file"></span> <spring:message code="decorator.menu.manual.delegat"/>
											</a>
										</li>
									</c:when>
									<c:when test="${isRolActualAuditor}">
										<li>
											<a href="https://github.com/GovernIB/pinbal/raw/pinbal-1.4/doc/pdf/04_pinbal_usuari_auditor.pdf" target="_blank">
												<span class="fa fa-file"></span> <spring:message code="decorator.menu.manual.auditor"/>
											</a>
										</li>
									</c:when>
									<c:when test="${isRolActualSuperauditor}">
										<li>
											<a href="https://github.com/GovernIB/pinbal/raw/pinbal-1.4/doc/pdf/05_pinbal_usuari_superauditor.pdf" target="_blank">
												<span class="fa fa-file"></span> <spring:message code="decorator.menu.manual.superauditor"/>
											</a>
										</li>
									</c:when>
								</c:choose>
								<li>
									<a id="menu_user_logout" href="<c:url value="/usuari/logout"/>">
										<i class="fa fa-power-off"></i> <spring:message code="decorator.menu.accions.desconectar"/>
									</a>
								</li>
							</ul>
							<script type="application/javascript">
								$("#menu_user").dropdown();
							</script>
						</li>

					</ul>
					<div class="clearfix"></div>
					<%------------------------ MENU BUTTONS ------------------------%>
					<div class="btn-group navbar-btn navbar-right">
						<c:choose>
						<c:when test="${isRolActualAdministrador}">
							<a href="<c:url value="/admin/consulta"/>" class="btn btn-primary"><spring:message code="decorator.menu.consultes.realitzades"/></a>
							<a href="<c:url value="/estadistiques"/>" class="btn btn-primary"><spring:message code="decorator.menu.estadistiques"/></a>
							<a href="<c:url value="/informe"/>" class="btn btn-primary"><spring:message code="decorator.menu.informes"/></a>
							<a href="<c:url value="/integracio"/>" class="btn btn-primary"><spring:message code="decorator.menu.integracions"/></a>
							<div class="btn-group">
								<button id="menu_adm_gestio" data-toggle="dropdown" class="btn btn-primary dropdown-toggle"><spring:message code="decorator.menu.gestionar"/>&nbsp;<span class="caret caret-white"></span></button>
								<ul class="dropdown-menu">
									<li><a href="<c:url value="/entitat"/>"><spring:message code="decorator.menu.entitats"/></a></li>
									<li><a href="<c:url value="/servei"/>"><spring:message code="decorator.menu.serveis"/></a></li>
									<li><a href="<c:url value="/organgestor"/>"><spring:message code="decorator.menu.organgestor"/></a></li>
									<li class="divider"/>
									<li><a href="<c:url value="/usuari/username"/>"><spring:message code="decorator.menu.canvi.usuari"/></a></li>
									<li><a href="<c:url value="/usuari/usernames/change"/>"><spring:message code="decorator.menu.canvi.usuari.codis"/></a></li>
								</ul>
								<script type="application/javascript">
									$("#menu_adm_gestio").dropdown();
								</script>
							</div>
							<div class="btn-group">
								<button id="menu_adm_config" data-toggle="dropdown" class="btn btn-primary dropdown-toggle"><spring:message code="decorator.menu.configurar"/>&nbsp;<span class="caret caret-white"></span></button>
								<ul class="dropdown-menu">
									<li><a href="<c:url value="/config"/>"> <spring:message code="decorator.menu.config.properties"/></a></li>
									<li><a href="<c:url value="/cache"/>"><spring:message code="decorator.menu.caches"/></a></li>
									<li><a href="<c:url value="/avis"/>"><spring:message code="decorator.menu.avisos"/></a></li>
									<li><a href="<c:url value="/scsp/paramconf"/>"><spring:message code="decorator.menu.scsp.parametres.configuracio"/></a></li>
									<li><a href="<c:url value="/scsp/emissorcert"/>"><spring:message code="decorator.menu.scsp.emissor.certificat"/></a></li>
									<li><a href="<c:url value="/scsp/claupublica"/>"><spring:message code="decorator.menu.scsp.claus.publiques"/></a></li>
									<li><a href="<c:url value="/scsp/clauprivada"/>"><spring:message code="decorator.menu.scsp.clau.privada"/></a></li>
									<li><a href="<c:url value="/limitConRec"/>"><spring:message code="decorator.menu.limit.consulta.recobriment"/></a></li>
									<li><a href="<c:url value="/aplicacioClient"/>"><spring:message code="decorator.menu.aplicacio.client"/></a></li>
								</ul>
								<script type="application/javascript">
									$("#menu_adm_config").dropdown();
								</script>
							</div>
						</c:when>
						<c:when test="${isRolActualRepresentant}">
							<c:if test="${isRepresentantEntitatActual}">
								<a href="<c:url value="/representant/usuari"/>" class="btn btn-primary"><spring:message code="decorator.menu.usuaris"/></a>
								<a href="<c:url value="/procediment"/>" class="btn btn-primary"><spring:message code="decorator.menu.procediments"/></a>
								<a href="<c:url value="/organgestor"/>" class="btn btn-primary"><spring:message code="decorator.menu.organgestor"/></a>
								<a href="<c:url value="/estadistiques"/>" class="btn btn-primary"><spring:message code="decorator.menu.estadistiques"/></a>
								<a href="<c:url value="/informeRepresentant"/>" class="btn btn-primary"><spring:message code="decorator.menu.informes"/></a>
							</c:if>
						</c:when>
						<c:when test="${isRolActualDelegat}">
							<c:if test="${isDelegatEntitatActual}">
								<a href="<c:url value="/consulta"/>" class="btn btn-primary"><spring:message code="decorator.menu.consultes.simples"/></a>
								<a href="<c:url value="/consulta/multiple"/>" class="btn btn-primary">
									<spring:message code="decorator.menu.consultes.multiples"/>
									<c:if test="${countConsultesMultiplesPendents gt 0}"><span class="badge badge-warning">${countConsultesMultiplesPendents}</span></c:if>
								</a>
								<c:if test="${not empty sessionServeis}">
                                    <div class="btn-group">
                                        <button id="btNovaConsulta" type="button" class="btn btn-primary dropdown-toggle" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
                                            <spring:message code="decorator.menu.consulta.nova"/>
                                            <span class="caret"></span>
                                        </button>
                                        <ul id="novaConsultaMenu" class="dropdown-menu dropdown-menu-right nova-consulta-menu" aria-labelledby="btNovaConsulta">
                                            <li class="nova-consulta-filter">
                                                <input type="text" id="filterServeis" class="form-control input-sm" placeholder="Cerca serveis..." autocomplete="off"/>
                                            </li>
                                            <li role="separator" class="divider"></li>
                                            <!-- Servei preferit al principi -->
                                            <c:if test="${not empty dadesUsuariActual.serveiCodi}">
                                                <c:forEach var="servei" items="${sessionServeis}">
                                                    <c:if test="${servei.codi == dadesUsuariActual.serveiCodi}">
                                                        <li class="nova-consulta-item default-service" data-text="${fn:toLowerCase(servei.codi)} ${fn:toLowerCase(servei.descripcio)}">
                                                            <a href="<c:url value="/consulta/${servei.codiUrlEncoded}/new"/>">${servei.descripcio} (${servei.codi})</a>
                                                        </li>
                                                    </c:if>
                                                </c:forEach>
                                            </c:if>
                                            <!-- Resta de serveis -->
                                            <c:forEach var="servei" items="${sessionServeis}">
                                                <c:if test="${empty dadesUsuariActual.serveiCodi || servei.codi != dadesUsuariActual.serveiCodi}">
                                                    <li class="nova-consulta-item" data-text="${fn:toLowerCase(servei.codi)} ${fn:toLowerCase(servei.descripcio)}">
                                                        <a href="<c:url value="/consulta/${servei.codiUrlEncoded}/new"/>">${servei.descripcio} (${servei.codi})</a>
                                                    </li>
                                                </c:if>
                                            </c:forEach>
                                        </ul>
                                    </div>
                                    <script type="application/javascript">
                                        (function() {
                                            var $menu = $("#novaConsultaMenu");
                                            var $input = $("#filterServeis");
                                            // When opening the dropdown, focus filter and lock current size so it won't change while filtering
                                            $("#btNovaConsulta").on("shown.bs.dropdown", function() {
                                                // Clear previous text and focus
                                                $input.val("");
                                                $input.focus();
                                                // Ensure all items are visible when opening
                                                $menu.find("li.nova-consulta-item").show();
                                            });
                                            // Prevent closing when clicking inside the filter input
                                            $input.on("click", function(e){ e.stopPropagation(); });
                                            // Live filter (matches both code and description)
                                            $input.on("keyup", function(){
                                                var q = $(this).val().toLowerCase();
                                                if (!q) {
                                                    $menu.find("li.nova-consulta-item").show();
                                                    return;
                                                }
                                                $menu.find("li.nova-consulta-item").each(function(){
                                                    var txt = $(this).data("text");
                                                    if (txt && txt.indexOf(q) !== -1) {
                                                        $(this).show();
                                                    } else {
                                                        $(this).hide();
                                                    }
                                                });
                                            });
                                        })();
                                    </script>
                                </c:if>
							</c:if>
						</c:when>
						<c:when test="${isRolActualAuditor}">
							<c:if test="${isAuditorEntitatActual}">
								<a href="<c:url value="/auditor/generar"/>" class="btn btn-primary"><spring:message code="decorator.menu.auditoria"/></a>
								<a href="<c:url value="/auditor"/>" class="btn btn-primary"><spring:message code="decorator.menu.consultes"/></a>
								<a href="<c:url value="/auditor/usuari"/>" class="btn btn-primary"><spring:message code="decorator.menu.usuaris"/></a>
							</c:if>
						</c:when>
						<c:when test="${isRolActualSuperauditor}">
							<a href="<c:url value="/superauditor/generar"/>" class="btn btn-primary"><spring:message code="decorator.menu.auditoria"/></a>
							<a href="<c:url value="/superauditor"/>" class="btn btn-primary"><spring:message code="decorator.menu.consultes"/></a>
						</c:when>
						</c:choose>
					</div>
				</div>
			</div>
		</div>
	</div>
	<div class="container-fluid container-main container-caib">
		<div id="contingut-avisos">
			<c:if test="${not empty avisos}">
				<div id="accordion">
					<c:forEach var="avis" items="${avisos}" varStatus="status">
							<div class="card avisCard ${avis.avisNivell == 'INFO' ? 'avisCardInfo':''} ${avis.avisNivell == 'WARNING' ? 'avisCardWarning':''} ${avis.avisNivell == 'ERROR' ? 'avisCardError':''}">
								<div data-toggle="collapse" data-target="#collapse${status.index}" class="card-header avisCardHeader">
									${avis.avisNivell == 'INFO' ? '<span class="fa fa-info-circle text-info"></span>':''} ${avis.avisNivell == 'WARNING' ? '<span class="fa fa-exclamation-triangle text-warning"></span>':''} ${avis.avisNivell == 'ERROR' ? '<span class="fa fa-exclamation-triangle text-danger"></span>':''} ${avis.assumpte}
								<button class="btn btn-default btn-xs pull-right"><span class="fa fa-chevron-down "></span></button>
								</div>
								<div id="collapse${status.index}" class="collapse" data-parent="#accordion">
									<div class="card-body avisCardBody" >${avis.missatge}</div>
								</div>
							</div>
					</c:forEach>
				</div>
			</c:if>
		</div>
		<div class="panel panel-default">
			<div class="panel-heading">
				<h2>
					<decorator:title />
				</h2>
			</div>
			<div class="panel-body">
				<div id="contingut-missatges"><pbl:missatges/></div>
				<decorator:body />
			</div>
		</div>
	</div>
	<div class="container-fluid container-foot container-caib">
		<div class="pull-left app-version"><p>PINBAL <pbl:versio/></p></div>
		<div class="pull-right govern-footer">
			<p>
				<img src="<c:url value="/img/govern-logo-neg.png"/>" style="height:30px" alt="<spring:message code="decorator.govern"/>" />
				<img src="<c:url value="/img/una_manera.png"/>" hspace="5" style="height:30px" alt="<spring:message code='decorator.logo.manera'/>" />
				<img src="<c:url value="/img/feder7.png"/>" hspace="5" style="height:35px" alt="<spring:message code='decorator.logo.feder'/>" />
				<img src="<c:url value="/img/uenegroma.png"/>" hspace="5" style="height:50px" alt="<spring:message code='decorator.logo.ue'/>" />
			</p>
		</div>
	</div>
</body>
</html>
