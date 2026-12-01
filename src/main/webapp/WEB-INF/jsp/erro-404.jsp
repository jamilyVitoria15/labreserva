<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<jsp:include page="/WEB-INF/jsp/fragmentos/cabecalho.jsp">
  <jsp:param name="titulo" value="Página não encontrada" />
</jsp:include>
<h1>Página não encontrada (404)</h1>
<p>O endereço acessado não existe no LabReserva.</p>
<a class="botao" href="${pageContext.request.contextPath}/agenda">Voltar para a agenda</a>
<jsp:include page="/WEB-INF/jsp/fragmentos/rodape.jsp" />
