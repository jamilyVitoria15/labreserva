<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<jsp:include page="/WEB-INF/jsp/fragmentos/cabecalho.jsp">
  <jsp:param name="titulo" value="Erro interno" />
</jsp:include>
<h1>Erro interno (500)</h1>
<p>Algo deu errado do nosso lado. Tente novamente em instantes.</p>
<a class="botao" href="${pageContext.request.contextPath}/agenda">Voltar para a agenda</a>
<jsp:include page="/WEB-INF/jsp/fragmentos/rodape.jsp" />
