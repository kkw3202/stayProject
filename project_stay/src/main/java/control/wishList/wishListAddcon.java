package control.wishList;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import model.WishList.WishListDAO;

@WebServlet("/wishListAddcon.do")
public class wishListAddcon extends HttpServlet {

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		reqPro(request, response);
	}
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		reqPro(request, response);
	}

	protected void reqPro(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("utf-8");
		
		WishListDAO wdao = new WishListDAO();

		int acc_code = Integer.parseInt(request.getParameter("acc_code"));
		HttpSession session = request.getSession(false);
		
		if(session!=null) {
			
			String user_email = (String) session.getAttribute("user_email");
			// 찜하기 버튼 누를시 해제하기 / 추가하기 수정버전 - 26년 12월 19일 수정
			String book_checkin_date = request.getParameter("book_checkin_date");
			String book_checkout_date = request.getParameter("book_checkout_date");
			ArrayList<Integer> wishes = wdao.getWishList(user_email);

			boolean isWish = false;
			for (int i = 0; i < wishes.size(); i++) {
				if (wishes.get(i) == acc_code) {
					isWish = true;
					break;
				}
			}

			// 이미 찜한 숙소면 찜 삭제하기 메소드, 아니면 추가하는 메소드 실행
			if (isWish) {
				wdao.deleteWishByAcc(user_email, acc_code);
			} else {
				wdao.addWishList(user_email, acc_code);
			}

			String accList = request.getParameter("accList");

			// 목록(list)에서 온 게 아닐 때만 상세 페이지로 이동
			if (accList != null) {
				// 검색 목록에서 눌렀을 때 -> 다시 검색 목록으로 복귀 (날짜 / 도시 / 숙소유형 유지하면서)
				String url = "/searchingListProc.do?selectedDays=" + book_checkin_date
						   + "&selectedDays=" + book_checkout_date;
				request.getRequestDispatcher(url).forward(request, response);
			} else {
				// 숙소 상세에서 눌렀을 때 -> 기존처럼 숙소 상세 페이지로 복귀
				response.sendRedirect("accInfoProc.do?acc_code=" + acc_code 
							+ "&book_checkin_date=" + book_checkin_date
							+ "&book_checkout_date=" + book_checkout_date);
			}
			
		}else {
			// 세션 없을때 처리..
			PrintWriter out = response.getWriter();
			out.print("<script type=\"text/javascript\" defer=\"defer\">");
			out.print("alert('로그인 후 이용 가능합니다');");
			out.print("</script>");
		}
		
	}
}