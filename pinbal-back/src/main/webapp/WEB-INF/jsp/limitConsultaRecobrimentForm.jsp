<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib tagdir="/WEB-INF/tags/pinbal" prefix="pbl"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form"%>
<c:choose>
	<c:when test="${empty limitConsultaRecobrimentCommand.id}"><c:set var="titol"><spring:message code="limit.consulta.recobriment.form.titol.crear"/></c:set></c:when>
	<c:otherwise><c:set var="titol"><spring:message code="limit.consulta.recobriment.form.titol.modificar"/></c:set></c:otherwise>
</c:choose>
<html>
<head>
	<title>${titol}</title>
	<link href="<c:url value="/webjars/select2/4.0.6-rc.1/dist/css/select2.min.css"/>" rel="stylesheet"/>
	<link href="<c:url value="/webjars/select2-bootstrap-theme/0.1.0-beta.10/dist/select2-bootstrap.min.css"/>" rel="stylesheet"/>
	<script src="<c:url value="/webjars/select2/4.0.6-rc.1/dist/js/select2.min.js"/>"></script>
	<script src="<c:url value="/webjars/select2/4.0.6-rc.1/dist/js/i18n/${requestLocale}.js"/>"></script>
<%--	<script src="<c:url value="/js/select2-locales/select2_${requestLocale}.full.min.js"/>"></script>--%>
	<script src="<c:url value="/js/webutil.common.js"/>"></script>
	<script src="<c:url value="/js/webutil.modal.js"/>"></script>
	<dis:modalHead/>
</head>
<body>
<c:url value="/modal/limitConRec/save" var="formAction"/>
<form:form action="${formAction}" method="post" cssClass="form-horizontal" modelAttribute="limitConsultaRecobrimentCommand" role="form">
	<form:hidden path="id"/>
	<pbl:inputText name="usuariCodi" textKey="limit.consulta.recobriment.grid.usuariCodi" required="true"/>
	<pbl:inputText name="descripcio" textKey="limit.consulta.recobriment.grid.descripcio" required="true"/>

	<pbl:inputNumber name="limitMinutLaboral" textKey="limit.consulta.recobriment.grid.limitMinutLaboral" placeholder="${placeholderLimitMinutLaboral}"/>
	<pbl:inputNumber name="limitMinutNoLaboral" textKey="limit.consulta.recobriment.grid.limitMinutNoLaboral" placeholder="${placeholderLimitMinutNoLaboral}"/>
	<pbl:inputNumber name="limitDiaLaboral" textKey="limit.consulta.recobriment.grid.limitDiaLaboral" placeholder="${placeholderLimitDiaLaboral}"/>
	<pbl:inputNumber name="limitDiaNoLaboral" textKey="limit.consulta.recobriment.grid.limitDiaNoLaboral" placeholder="${placeholderLimitDiaNoLaboral}"/>

	<div id="modal-botons">
		<button id="addBustiaButton" type="submit" class="btn btn-success"><span class="fa fa-save"></span> <spring:message code="comu.boto.guardar"/></button>
		<a href="<c:url value="/limitConRec"/>" class="btn btn-default" data-modal-cancel="true"><spring:message code="comu.boto.cancelar"/></a>
	</div>
</form:form>
</body>
</html>
