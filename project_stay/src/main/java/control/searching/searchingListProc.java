	package control.searching;
	
	import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import model.Handler.pagingHandler.pagingHandlerDAO;
import model.Handler.pagingHandler.pagingHandlerDTO;
import model.WishList.WishListDAO;
import model.common.search_accDTO;
import model.place.placeDAO;
import model.place.placeDTO;
	
	@WebServlet("/searchingListProc.do")
	public class searchingListProc extends HttpServlet {
		
		protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
			reqPro(request, response);
		}
		protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
			reqPro(request, response);
		}
	
		protected void reqPro(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
			request.setCharacterEncoding("UTF-8");
			
			placeDAO pdao = new placeDAO();
			placeDTO pdto = new placeDTO();
			search_accDTO sadto = new search_accDTO();
			
			
			ArrayList<search_accDTO> sa_arr = new ArrayList<search_accDTO>();
			
			String[] selectedDays = request.getParameterValues("selectedDays");
			String city_name = request.getParameter("city_name");
			String acc_type = request.getParameter("acc_type");
			String acc_name = request.getParameter("acc_name"); // 일부만 검색해도 받아와짐!
			String book_checkin_date=null;
			String book_checkout_date=null;
			String orderBy = request.getParameter("orderBy");
			
			// 페이징 및 좌측 필터 파라미터 받기(26년 12월 21일 수정)
			String pageNum = request.getParameter("pageNum");
			String minPriceStr = request.getParameter("minPrice");
			String maxPriceStr = request.getParameter("maxPrice");
			String capacityStr = request.getParameter("capacity");
			String facility = request.getParameter("facility");
			
			if (orderBy == null) orderBy = "most";
			
			HttpSession session = request.getSession(false);
			
			if(selectedDays.length != 0) {
				boolean is_day_right = Integer.parseInt(selectedDays[0]) < Integer.parseInt(selectedDays[1]) ? true : false;
				
				
				if(is_day_right) {
					book_checkin_date = selectedDays[0];
					book_checkout_date = selectedDays[1];
				}else {
					book_checkin_date = selectedDays[1];
					book_checkout_date = selectedDays[0];
				}
			}
			
			try {
				sa_arr = pdao.do_searching(city_name, acc_type, acc_name, book_checkin_date, book_checkout_date, orderBy);
			} catch (ParseException e) {
				e.printStackTrace();
			}
			
			// 문자열로 온 금액 필터를 기본 int로 바꾸는 단계
			int minPrice = 0;
			if(minPriceStr != null && !minPriceStr.equals("")) {
				minPrice = Integer.parseInt(minPriceStr);
			}

			int maxPrice = 0;
			if(maxPriceStr != null && !maxPriceStr.equals("")) {
				maxPrice = Integer.parseInt(maxPriceStr);
			}

			int capacity = 0;
			if(capacityStr != null && !capacityStr.equals("")) {
				capacity = Integer.parseInt(capacityStr);
			}

			// 조건에 맞는 숙소만 새 리스트(arr)에 담기
			ArrayList<search_accDTO> arr = new ArrayList<search_accDTO>();

			for(int i = 0; i<sa_arr.size(); i++) {
				search_accDTO dto = sa_arr.get(i);
				boolean pass = true;
				
				// prt_room_price("49,000") 쉼표 제거 후 int 변환
				int roomPrice = 0;
				
				if(dto.getPrt_room_price() != null && !dto.getPrt_room_price().equals("")) {
					roomPrice = Integer.parseInt(dto.getPrt_room_price().replace(",", ""));
				}
				
				if(minPrice > 0) {
					if(roomPrice < minPrice) {
						pass = false;
					}
				}
				if(maxPrice > 0) {
					if(roomPrice > maxPrice) {
						pass = false;
					}
				}
				if(capacity > 0) {
					if(dto.getMax_room_capacity() < capacity) {
						pass = false;
					}
				}
				if(facility != null && !facility.equals("")) {
					if (dto.getAcc_facility() == null || !dto.getAcc_facility().contains(facility)) {
						pass = false;
					}
				}

				if(pass == true) {
					arr.add(dto);
				}
			}
			
			// 페이징 단계
			// 페이징 계산 (한 페이지에 5개씩, 페이지 번호 5개씩)
			int count = arr.size();
			int pageSize = 5;
			int pageBlock = 5;
			
			// 인스턴스화 (페이징)
			pagingHandlerDAO phdao = new pagingHandlerDAO();
			pagingHandlerDTO phdto = phdao.getPaging(pageNum, count, pageSize, pageBlock);
			
			// 현재 페이지에 보여줄 5개만 골라서 새 리스트(page_arr)에 담기
			int startRow = phdto.getStartRow();
			int endRow = startRow + pageSize;
			if(endRow > count) {
				endRow = count; 
			}

			ArrayList<search_accDTO> page_arr = new ArrayList<search_accDTO>();
			for(int i = startRow; i < endRow; i++) {
				page_arr.add(arr.get(i));
			}
			
			
			
			if(session != null) {
				String user_email = (String) session.getAttribute("user_email");
				if(user_email != null) {
					WishListDAO wdao = new WishListDAO();
					ArrayList<Integer> wishes = wdao.getWishList(user_email);
					ArrayList<Integer> send_wishes = new ArrayList<Integer>();
	
					for(int i = 0; i<wishes.size(); i++) {
						for(search_accDTO sa_a_code : sa_arr) {
							if(sa_a_code.getAcc_code() == wishes.get(i)) {
								send_wishes.add(wishes.get(i));
								break;
							}
						}
					}
					
					request.setAttribute("wishes", send_wishes);
				}
			}
	
			// request.setAttribute("sa_arr", page_arr);
			request.setAttribute("sa_arr", page_arr);
			
			request.setAttribute("city_name", city_name);
			request.setAttribute("acc_type", acc_type);
			request.setAttribute("acc_name", acc_name); 
			request.setAttribute("book_checkin_date", book_checkin_date);
			request.setAttribute("book_checkout_date", book_checkout_date);
			request.setAttribute("orderBy", orderBy);
			
			// 좌측 필터 넘기는 부분
			request.setAttribute("minPrice", minPriceStr);
			request.setAttribute("maxPrice", maxPriceStr);
			request.setAttribute("capacity", capacityStr);
			request.setAttribute("facility", facility);
			
			// 페이징 버튼 넘기기
			request.setAttribute("count", count);
			request.setAttribute("pageNum", phdto.getCurrentPage());
			request.setAttribute("startPage", phdto.getStartPage());
			request.setAttribute("endPage", phdto.getEndPage());
			request.setAttribute("pageCount", phdto.getPageCount());
			request.setAttribute("pageBlock", phdto.getPageBlock());
			
			RequestDispatcher rd = request.getRequestDispatcher("/index.jsp?section=searching/searchList.jsp");
			rd.forward(request, response);
			
		}
	}