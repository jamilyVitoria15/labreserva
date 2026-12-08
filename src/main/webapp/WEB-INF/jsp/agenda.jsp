<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="raiz" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/jsp/fragmentos/cabecalho.jsp">
  <jsp:param name="titulo" value="Agenda" />
</jsp:include>
<h1>Agenda semanal</h1>
<c:choose>
  <c:when test="${empty laboratorio}">
    <p>Não há laboratórios ativos cadastrados.</p>
  </c:when>
  <c:otherwise>
    <form method="get" action="${raiz}/agenda">
      <label for="lab">Laboratório</label>
      <select id="lab" name="lab">
        <c:forEach var="lab" items="${laboratorios}">
          <option value="${lab.id}" ${lab.id == laboratorio.id ? 'selected' : ''}>
            <c:out value="${lab.codigo} - ${lab.nome}" />
          </option>
        </c:forEach>
      </select>
      <input type="hidden" name="semana" value="${inicioSemana}">
      <button type="submit">Ver agenda</button>
    </form>

    <p class="navegacao">
      <a href="${raiz}/agenda?lab=${laboratorio.id}&amp;semana=${semanaAnterior}">&laquo; Semana anterior</a>
      <strong>Semana de ${inicioSemana}</strong>
      <a href="${raiz}/agenda?lab=${laboratorio.id}&amp;semana=${proximaSemana}">Próxima semana &raquo;</a>
    </p>

    <table class="agenda">
      <thead>
        <tr>
          <th>Hora</th>
          <c:forEach var="dia" items="${dias}">
            <th><c:out value="${dia}" /></th>
          </c:forEach>
        </tr>
      </thead>
      <tbody>
        <c:forEach var="linha" items="${linhas}">
          <tr>
            <th>${linha.hora}</th>
            <c:forEach var="celula" items="${linha.celulas}">
              <td class="celula-${celula}">
                <c:choose>
                  <c:when test="${celula == 'LIVRE'}">Livre</c:when>
                  <c:when test="${celula == 'PENDENTE'}">Pendente</c:when>
                  <c:otherwise>Confirmada</c:otherwise>
                </c:choose>
              </td>
            </c:forEach>
          </tr>
        </c:forEach>
      </tbody>
    </table>
    <p><a class="botao" href="${raiz}/reservas/nova">Nova reserva</a></p>
  </c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/jsp/fragmentos/rodape.jsp" />
