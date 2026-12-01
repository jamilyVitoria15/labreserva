<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="raiz" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="pt-BR">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><c:out value="${param.titulo}" /> · LabReserva</title>
  <link rel="stylesheet" href="${raiz}/css/estilo.css">
</head>
<body>
<header class="topo">
  <a class="marca" href="${raiz}/agenda">LabReserva</a>
  <c:if test="${not empty usuarioLogado}">
    <nav>
      <a href="${raiz}/agenda">Agenda</a>
      <a href="${raiz}/reservas/nova">Nova reserva</a>
      <a href="${raiz}/minhas-reservas">Minhas reservas</a>
      <c:if test="${usuarioLogado.perfil == 'ADMIN'}">
        <a href="${raiz}/admin/pendentes">Pendentes</a>
        <a href="${raiz}/admin/laboratorios">Laboratórios</a>
        <a href="${raiz}/admin/dashboard">Dashboard</a>
      </c:if>
    </nav>
    <span>
      <c:out value="${usuarioLogado.nome}" />
      <form class="inline" method="post" action="${raiz}/logout">
        <button type="submit">Sair</button>
      </form>
    </span>
  </c:if>
</header>
<main class="conteudo">
  <c:if test="${not empty mensagem}">
    <div class="aviso sucesso"><c:out value="${mensagem}" /></div>
  </c:if>
  <c:if test="${not empty erros}">
    <div class="aviso erro">
      <ul>
        <c:forEach var="erro" items="${erros}">
          <li><c:out value="${erro}" /></li>
        </c:forEach>
      </ul>
    </div>
  </c:if>
