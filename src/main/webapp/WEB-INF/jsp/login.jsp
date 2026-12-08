<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="raiz" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/jsp/fragmentos/cabecalho.jsp">
  <jsp:param name="titulo" value="Entrar" />
</jsp:include>
<h1>Entrar</h1>
<form method="post" action="${raiz}/login">
  <label for="email">E-mail</label>
  <input type="email" id="email" name="email" value="<c:out value='${emailLembrado}' />" required>

  <label for="senha">Senha</label>
  <input type="password" id="senha" name="senha" required>

  <label>
    <input type="checkbox" name="lembrar" value="1" ${not empty emailLembrado ? 'checked' : ''}>
    Lembrar meu e-mail
  </label>

  <button type="submit">Entrar</button>
</form>
<jsp:include page="/WEB-INF/jsp/fragmentos/rodape.jsp" />
