class Fee{
  int calc(int amount,String area)
  {
    int fee=amount>=5000?0:600;
      if(area.equals("離島")||area.equals("沖縄"))
          { fee+=500; }
	return fee;
  }
}
