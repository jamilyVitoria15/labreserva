<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<jsp:include page="/WEB-INF/jsp/fragmentos/cabecalho.jsp">
  <jsp:param name="titulo" value="Acesso negado" />
</jsp:include>
<h1>Acesso negado (403)</h1>
<p>Você não tem permissão para acessar esta página.</p>
<a class="botao" href="${pageContext.request.contextPath}/agenda">Voltar para a agenda</a>
<jsp:include page="/WEB-INF/jsp/fragmentos/rodape.jsp" />
